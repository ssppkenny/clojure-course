---
id: clojure/multimethods
title: Multimethods and Hierarchies
source: original
requires: [clojure/more-capable-functions, clojure/records-and-protocols]
---
A protocol picks an implementation by the **type** of its first argument. That is fast and covers most needs, but sometimes
the choice depends on something else: a key in a map, a range of numbers, or the kinds of two arguments together.
**Multimethods** let you choose with any function you like. This lesson goes beyond the short introduction in the lesson on
functions. It covers dispatch functions, defaults, dispatching on two arguments, hierarchies of keywords and classes,
resolving ties, and how multimethods compare with protocols.

## The two parts

A multimethod has a **dispatch function**, given to `defmulti`, and any number of **methods**, given to `defmethod`. Each
call runs the dispatch function on the arguments, and the method whose dispatch value matches the result does the work:

```clojure
(defmulti greet :lang)

(defmethod greet :en [person] (str "Hello, " (:name person)))
(defmethod greet :no [person] (str "Hei, " (:name person)))

(greet {:lang :no :name "Ana"})    ; => "Hei, Ana"
```

The dispatch function can compute anything. Here it sorts numbers into ranges:

```clojure
(defmulti size-label (fn [n] (cond (< n 10) :small (< n 100) :medium :else :large)))
(defmethod size-label :small [n] "a few")
(defmethod size-label :medium [n] "dozens")
(defmethod size-label :large [n] "lots")

(size-label 42)    ; => "dozens"
```

## The default

If no method matches, the call throws. A method for the special dispatch value `:default` catches everything else:

```clojure
(greet {:lang :fr :name "Bo"})      ; throws IllegalArgumentException: No method
(defmethod greet :default [person] (str "Hi, " (:name person)))
(greet {:lang :fr :name "Bo"})      ; => "Hi, Bo"
```

## Open for extension

`defmethod` can be written anywhere, in any namespace, long after the `defmulti`. A library can define a multimethod, and
your code can add a method for your own data without changing the library. `methods` returns all the current methods as a
map from dispatch value to function, and `remove-method` takes one away.

```clojure
(contains? (methods greet) :no)    ; => true
```

## Dispatching on more than one thing

The dispatch value can be a vector, which lets the choice depend on several arguments at once. This is hard to do with
protocols, which only look at the first one:

```clojure
(defmulti combine (fn [a b] [(:unit a) (:unit b)]))
(defmethod combine [:m :m] [a b] {:unit :m :value (+ (:value a) (:value b))})
(defmethod combine [:m :cm] [a b] {:unit :m :value (+ (:value a) (/ (:value b) 100))})

(combine {:unit :m :value 2} {:unit :cm :value 50})   ; => {:unit :m, :value 5/2}
```

## Hierarchies

Often several dispatch values should share a method. `derive` says that one keyword **is a** kind of another, and a method
for the parent then also serves the child. Keywords in the global hierarchy must have a namespace, and `::` is a short way to
write one with the current namespace:

```clojure
(derive ::poodle ::dog)
(derive ::dog ::animal)

(isa? ::poodle ::animal)    ; => true
(parents ::poodle)          ; => #{::dog}
(ancestors ::poodle)        ; => #{::dog ::animal}
```

When dispatching, a multimethod compares with `isa?`, not with `=`:

```clojure
(defmulti noise :kind)
(defmethod noise ::dog [_] "woof")
(defmethod noise ::animal [_] "...")

(noise {:kind ::poodle})    ; => "woof"
```

The poodle has no method of its own. The `::dog` method wins over the `::animal` one because it is the more specific of the
two.

### Classes are in the hierarchy too

`isa?` also understands Java classes and interfaces, so you can dispatch on `class` and write one method for a whole family
of types:

```clojure
(isa? Long Number)     ; => true

(defmulti describe class)
(defmethod describe Number [x] "a number")
(defmethod describe CharSequence [x] "some text")

[(describe 3) (describe 2.5) (describe "hi")]    ; => ["a number" "a number" "some text"]
```

### Ties and prefer-method

If a value inherits from two parents, and each has a method, neither is more specific, and the call throws an error about
multiple methods matching. `prefer-method` breaks the tie:

```clojure
(derive ::seaplane ::boat)
(derive ::seaplane ::plane)
(defmulti travel :kind)
(defmethod travel ::boat [_] :sails)
(defmethod travel ::plane [_] :flies)

(travel {:kind ::seaplane})        ; throws: Multiple methods match
(prefer-method travel ::plane ::boat)
(travel {:kind ::seaplane})        ; => :flies
```

### Hierarchies of your own

`derive` on its own changes a single global hierarchy shared by all the code in the program. For a hierarchy that belongs to
one part of your program, build a value with `make-hierarchy`, `derive` into it, and tell the `defmulti` about it with
`:hierarchy` and the **var** (`#'name`), so that later changes are seen:

```clojure
(def colours
  (-> (make-hierarchy)
      (derive :crimson :red)
      (derive :scarlet :red)))

(isa? colours :crimson :red)    ; => true

(defmulti warmth identity :hierarchy #'colours)
(defmethod warmth :red [_] :warm)
(defmethod warmth :default [_] :unknown)

(warmth :scarlet)    ; => :warm
```

A hierarchy of your own also allows keywords without a namespace, as here.

## A trap when you experiment

`defmulti` does nothing if the name is already defined, which protects existing methods when a file is reloaded. It also
means that changing the dispatch function and evaluating the `defmulti` again quietly keeps the old one. Remove the old
definition first with `(ns-unmap *ns* 'name)`, and then evaluate the `defmulti` again.

## Multimethods or protocols?

| | Protocols | Multimethods |
|---|---|---|
| choose by | the type of the first argument | anything you can compute |
| several arguments | no | yes, with a vector |
| hierarchies | Java types only | `derive`, your own hierarchies |
| speed | fast | a little slower |
| several related functions | grouped in one protocol | one multimethod each |

Start with a protocol when the choice is by type. Reach for a multimethod when it isn't.

## Summary

`defmulti` names a dispatch function, and `defmethod` adds a method for a dispatch value, from anywhere. `:default` catches the
rest. Dispatch values can be vectors, for choosing on several arguments. `derive` and `isa?` build hierarchies of keywords,
Java classes are already in one, the most specific method wins, and `prefer-method` breaks ties. `make-hierarchy` with
`:hierarchy #'h` keeps a hierarchy local.
