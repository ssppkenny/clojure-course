---
id: clojure/let
title: Let
source: original
requires: [clojure/functional-things]
---
Long expressions get hard to read, especially when the same sub-calculation appears twice. The fix is to give
intermediate results names. `def` is not the right tool for that, because its names live forever and are visible
everywhere. What you want is a name that exists only for a few lines. That is `let`, and this lesson shows how it
works, what it makes possible, and two handy shortcuts built on it.

## Local names with `let`

Here is a bill calculator written without any names:

```clojure
(defn total-bill [subtotal tip-rate tax-rate]
  (+ (+ subtotal (* subtotal tip-rate))
     (* (+ subtotal (* subtotal tip-rate)) tax-rate)))
```

`(+ subtotal (* subtotal tip-rate))` appears twice, and a reader has to work out that it means "subtotal with tip".
With `let`:

```clojure
(defn total-bill [subtotal tip-rate tax-rate]
  (let [with-tip (+ subtotal (* subtotal tip-rate))
        tax      (* with-tip tax-rate)]
    (+ with-tip tax)))
```

`let` takes a **vector of bindings** (name, value, name, value ...) followed by a body. The bindings are made in
order, and each one can use the ones before it, as `tax` uses `with-tip`. The value of the whole `let` is the value
of its last body expression. When it finishes, the names vanish; they never existed outside it.

You can put several expressions in the body (say, a `println` to see an intermediate value), but only the last
decides the result.

## Why not `def` inside a function?

It is tempting to write `(def with-tip ...)` inside the function. Don't. `def` creates a **global** name in the
namespace, so every call overwrites it, other code can see it, and your "private" detail has become a shared
variable. Two calls running at once would trample each other's value. `let` is the right tool: its names are
private to the expression.

## Let and `fn`: precomputing for later

Combine `let` with `fn` and you get something useful. Do the expensive or repeated work **once**, outside the
function you return, and let the function remember the results:

```clojure
(defn make-converter [rates currency]
  (let [rate (get rates currency)]       ; looked up once
    (fn [amount]
      (* amount rate))))

(def to-euros (make-converter {:eur 0.92 :gbp 0.79} :eur))
(to-euros 100)        ; => 92.0
```

`rate` is visible only inside the `let`, but the returned function carries it away with it (the closure from the
last lesson). Each call to `to-euros` just multiplies; it never repeats the lookup. And inside the function you
can use descriptive names for what was computed outside.

## Two shortcuts: `if-let` and `when-let`

A very common pattern is: "look something up, and if it is there, do something with it". Written in full:

```clojure
(let [email (:email user)]
  (if email
    (str "Mail to " email)
    "No email on file"))
```

`if-let` folds the binding and the test into one. The value is bound to the name, and its truthiness picks the
branch:

```clojure
(if-let [email (:email user)]
  (str "Mail to " email)        ; email is available here
  "No email on file")           ; and not here
```

`when-let` is the same without an "else": it returns `nil` when the value is falsey. Both are especially good at
avoiding the mistake of using `nil` in a calculation.

(The exercises call Java's `(.toUpperCase s)` on a string. That dot syntax is covered in a later lesson. For now, read it as "call the
`toUpperCase` method of this string".)

## Where names are visible

A name bound by `let` exists **only inside** that `let`. This is called *lexical scope*. Using it elsewhere fails
with `Unable to resolve symbol`, which is the correct behaviour rather than a bug:

```clojure
(let [x 10]
  (println x))          ; fine
(println x)             ; error: x is not defined out here
```

Inner bindings can **shadow** outer ones with the same name. This is legal and sometimes useful, but easy to
overlook when reading:

```clojure
(let [name "outer"]
  (let [name "inner"]
    name))               ; => "inner"

(let [price 10
      price (* price 2)]   ; a later binding may reuse a name: now price is 20
  price)
```

Also remember that `let` does not create vars. The names it makes are ordinary local values and cannot be looked
up as `#'name`.

## Use it generously

Experienced Clojure programmers use `let` constantly. When a computation has several steps, put each step in the
binding vector and give it a name that says what it means. The function then reads like a short recipe, and the
next person to read it, probably you, will be grateful.

## Summary

- `let` binds local names, in order, for the length of its body.
- Use it instead of `def` inside functions.
- Put work in a `let` *outside* a returned `fn` to do it once.
- `if-let` and `when-let` combine a lookup with a test.
- Names exist only inside their `let`, and inner ones may shadow outer ones.
