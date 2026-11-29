---
id: clojure/functional-things
title: Functional Things
source: original
requires: [clojure/more-capable-functions]
---
People call Clojure a *functional* language. The defining idea is that **functions are ordinary values**. You can
store one in a name, pass it to another function, return it from a function, and build new ones while the program
runs. Once that sinks in, a surprising amount of code that would need loops and special cases elsewhere shrinks to
a line or two. This lesson shows how.

## A function is a value

You have already named functions with `defn`. Evaluate the name alone, without brackets, and you get the function
itself. You can bind it to another name, or hand it to something else:

```clojure
(defn warm? [temp] (> temp 20))

(def hot-enough? warm?)           ; another name for the same function
(hot-enough? 25)                  ; => true

(defn try-with-30 [pred]          ; takes a function as an argument
  (pred 30))

(try-with-30 warm?)               ; => true
(try-with-30 even?)               ; => true
(try-with-30 neg?)                ; => false
```

`try-with-30` has no idea what `pred` does. It just calls it. That is the whole point: the *what* is passed in, so
one function can serve many purposes.

## Making functions on the fly

`fn` creates a function without naming it, the way `(+ 2 3)` makes a number. It looks like `defn` minus the name:

```clojure
(fn [x] (* x 2))                  ; a function that doubles
((fn [x] (* x 2)) 21)             ; => 42, called immediately
(def double-it (fn [x] (* x 2)))  ; or kept under a name
```

For tiny one-off functions there is a shorthand, the **function literal**: `#( ... )`. Inside it, `%` is the
argument (or `%1`, `%2`, ... when there are several):

```clojure
#(* % 2)            ; same as (fn [x] (* x 2))
#(+ %1 %2 %3)       ; a function of three arguments
```

Use a literal for short, simple things and `fn` or `defn` when the body is longer or the function needs a name to
be understood. (You cannot nest one literal inside another.)

## Functions that make functions

Because `fn` is an expression, a function can *return* one, and the new function **remembers** the values around
it when it was created. That memory is called a **closure**:

```clojure
(defn multiplier [n]
  (fn [x] (* x n)))              ; n is remembered

(def triple (multiplier 3))
(def tenfold (multiplier 10))

(triple 5)      ; => 15
(tenfold 5)     ; => 50
```

`multiplier` is a small factory: each call produces a different function, each carrying its own `n`. This is how
you build "a version of this function, tuned for these settings".

## The standard toolkit

Clojure ships with several functions whose job is to build or use other functions.

**`apply`** calls a function with its arguments taken from a collection:

```clojure
(+ 1 2 3 4)                  ; => 10
(apply + [1 2 3 4])          ; => 10    the same, when the numbers arrive in a vector
(apply str ["a" "b" "c"])    ; => "abc"
```

**`partial`** fixes the first arguments of a function, giving you a function that takes the rest:

```clojure
(def add-ten (partial + 10))
(add-ten 5)                  ; => 15
```

**`complement`** gives the opposite of a predicate, and **`every-pred`** combines predicates so that all must pass:

```clojure
(def cold? (complement warm?))
(def small-even? (every-pred even? #(< % 10)))

(cold? 5)                    ; => true
(small-even? 4)              ; => true
(small-even? 12)             ; => false
```

Each of these replaces a little hand-written function you might otherwise have typed out.

## Updating values inside maps

Two functions apply *another function* to a value inside a map, and fit this style perfectly:

```clojure
(def counter {:name "visitors" :count 100})

(update counter :count inc)                 ; => {:name "visitors", :count 101}
(update counter :count + 5)                 ; extra arguments are passed to the function

(def shop {:name "Cafe" :stock {:beans 20}})
(update-in shop [:stock :beans] - 3)        ; reach down through a path of keys
(assoc-in shop [:stock :milk] 12)           ; or set a nested value
```

As always, they return new maps; the originals do not change.

## `defn` is `def` plus `fn`

`(defn triple [x] (* x 3))` is nothing more than shorthand for `(def triple (fn [x] (* x 3)))`. Defining a function
is just naming a function value. Nothing about it is special.

## Pure functions

Once you pass functions around, you cannot be sure when, how often or even whether another piece of code will
call yours: once, many times, later, or never. So functional programmers aim for **pure** functions: ones whose result depends only on
their arguments, and which do nothing else (no printing, no file changes, no clock). Pure functions are easy to
combine, test and reason about, and Clojure's immutable data makes them natural. Not everything can be pure,
since reading a file or updating a database are the point of some programs, but keep the impure parts few and
small, and the rest stays easy.

## Summary

- A function is a value: name it, pass it, return it.
- `fn` and `#(...)` create functions on the fly; closures remember their surroundings.
- `apply`, `partial`, `complement` and `every-pred` build and use functions for you.
- `update`, `update-in` and `assoc-in` change values inside maps by producing new maps.
- Prefer pure functions, and keep side effects at the edges.
