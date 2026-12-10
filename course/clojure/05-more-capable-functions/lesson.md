---
id: clojure/more-capable-functions
title: More Capable Functions
source: original
requires: [clojure/logic]
---
Almost everything in a Clojure program is a function, so it is worth knowing what functions can do beyond the
basics. This lesson adds six abilities: accepting different numbers of arguments, accepting *any* number of
them, choosing an implementation by the *kind* of argument, calling themselves safely, documenting themselves, and
checking their own inputs.

## Different numbers of arguments

A function can have several bodies, one per argument count, each in its own brackets. This is called
**multi-arity**:

```clojure
(defn scale
  ([x] (scale x 2))
  ([x factor] (* x factor)))

(scale 10)       ; => 20
(scale 10 5)     ; => 50
```

The shorter version supplies a default and calls the fuller one. This "fill in the defaults and delegate" pattern
is the usual way to write optional arguments, and it keeps the real logic in one place. Be careful to keep the
bodies about the same job: if they do unrelated things, you want separate functions.

## Any number of arguments

A `&` in the parameter list gathers the leftover arguments into a sequence:

```clojure
(defn describe [& args]
  (str "got " (count args) " arguments"))

(describe)             ; => "got 0 arguments"
(describe :a :b :c)    ; => "got 3 arguments"

(defn first-and-rest [x & more]
  [x more])

(first-and-rest 1 2 3) ; => [1 (2 3)]
(first-and-rest 1)     ; => [1 nil]    nothing left over gives nil
```

These are **variadic** functions. The difference from multi-arity is that there is a *single* body that receives
the extras as a collection. The `&` must be a separate symbol: `[& args]` works, but `[&args]` declares a
parameter literally named `&args`.

## Choosing by the kind of argument: multimethods

Suppose you want one operation, `area`, that behaves differently for circles and rectangles. A **multimethod**
splits the job in two: a *dispatch function* that classifies the arguments, and a separate implementation for each
class.

```clojure
(defmulti area :shape)          ; dispatch on the value of the :shape key

(defmethod area :circle [{:keys [radius]}]
  (* 3.14159 radius radius))

(defmethod area :rect [{:keys [width height]}]
  (* width height))

(area {:shape :circle :radius 2})    ; => 12.56636
(area {:shape :rect :width 3 :height 4})   ; => 12
```

The dispatch function can be anything: a keyword as above, or a function that looks at the whole argument.
Whatever it returns selects the method. A method for the dispatch value `:default` catches everything else; without
one, an unknown value throws an exception. Methods can be added later, even from another file, which makes
multimethods a good extension point. The lesson [Multimethods and Hierarchies](/lesson/clojure/multimethods) goes much further.

## Calling yourself, safely

A function may call itself. This sum of `1..n` does:

```clojure
(defn sum-to [n]
  (if (zero? n)
    0
    (+ n (sum-to (dec n)))))
```

It works for small `n` but each pending call takes space on the **stack**, so `(sum-to 100000)` fails with a
`StackOverflowError`. Clojure's answer is `recur`, which jumps back to the start of the function *without* growing
the stack. It must be the very last thing the function does. `loop` gives you a place to recur to without writing
a separate function, binding the starting values:

```clojure
(defn sum-to [n]
  (loop [i n, total 0]
    (if (zero? i)
      total
      (recur (dec i) (+ total i)))))     ; rebind i and total, go round again
```

`recur` is Clojure's general-purpose loop. Treat it as a **last resort**: before long you will know higher-level
functions for most jobs, and they read better. The lesson [Recursion](/lesson/clojure/recursion) covers `recur`, tail
position and `trampoline` in depth.

## Documenting a function

A string between the name and the parameters is a **docstring**. Unlike a comment, it stays attached to the
function:

```clojure
(defn scale
  "Multiplies x by factor (default 2)."
  ([x] (scale x 2))
  ([x factor] (* x factor)))

(doc scale)    ; prints the signature and the text
```

It is stored in the metadata of the function's var, which you can read with `(:doc (meta #'scale))`. For a
multi-arity function the docstring still goes right after the name.

## Checking inputs: pre- and post-conditions

A map placed right after the parameters can state what must hold. `:pre` lists expressions that must be truthy
when the function is called, and `:post` lists ones that must hold for the result, written with `%`:

```clojure
(defn percent [part whole]
  {:pre  [(pos? whole)]            ; must not divide by zero or a negative
   :post [(number? %)]}            ; the result must be a number
  (* 100.0 (/ part whole)))
```

A failed condition throws an `AssertionError`. It is a cheap way to catch misuse at the boundary of a function.

## Things that trip people up

- Two arities that overlap (say `[a b]` and `[& more]` both accept two arguments) will not compile. A variadic
  arity is allowed only if it is the one that takes the most.
- A single-arity function with several expressions in its body is different from a multi-arity function. Look at
  the parameter lists: one parameter list means one function.
- Forgetting the space after `&`.

## Summary

Multiple arities give optional arguments, `&` gives variable argument lists, multimethods choose an implementation
by the arguments, `loop`/`recur` loops without growing the stack, docstrings document, and `:pre`/`:post` check.

## New since the first edition: keyword arguments and maps

A function whose parameters end with `& {:keys [...]}` takes options as `:key value` pairs. Since Clojure 1.11 the caller
may pass those options as one **map** instead, which is handy when you already have the options in a map:

```clojure
(defn connect [host & {:keys [port timeout] :or {port 80 timeout 1000}}]
  [host port timeout])

(connect "example.org" :port 8080)       ; => ["example.org" 8080 1000]
(connect "example.org" {:port 8080})     ; => ["example.org" 8080 1000]
```
