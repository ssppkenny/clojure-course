---
id: clojure/records-and-protocols
title: Records and Protocols
source: original
requires: [clojure/destructuring]
---
Maps are Clojure's all-purpose way to describe a thing, and for most programs they are all you need. Two situations
push you toward something more specific: when you want the code to say clearly *what kind* of thing a value is, and
when you want one operation to behave differently depending on that kind. **Records** and **protocols** are the
tools for those two jobs. This lesson shows both, and when not to reach for them.

## The cost of maps

A map accepts any key, which is its strength and its weakness. Reading code that passes around
`{:degrees 21.5}` or `{:value 10 :unit :ml}` you cannot tell, without hunting for where the values are created,
what keys to expect. And because a map must cope with arbitrary keys, it is a little slower than a structure built
for a fixed set. Usually that speed difference is irrelevant. With very large amounts of data it is not.

## Records: maps with a declared shape

`defrecord` declares a **named type** with a fixed list of fields:

```clojure
(defrecord Celsius [degrees])
(defrecord Fahrenheit [degrees])
```

It also creates two functions to build instances: `->Celsius` takes the field values in order, and `map->Celsius`
takes a map whose keys match the field names.

```clojure
(def now (->Celsius 21.5))
(def later (map->Celsius {:degrees 23.0}))

(:degrees now)               ; => 21.5     a record is read like a map
```

The important point is that a **record is a map**. Every map function works on it:

```clojure
(count now)                  ; => 1
(keys now)                   ; => (:degrees)
(assoc now :degrees 25.0)    ; a new Celsius with a new value, still a Celsius
(assoc now :sensor "roof")   ; extra keys are allowed: it is still a Celsius, with one more entry
```

What you gain: the type is stated, so `(->Fahrenheit 70)` and `(->Celsius 21)` can't be confused; the fixed fields
make reading them faster; and the declaration documents the shape. `(instance? Celsius now)` and `(class now)` tell you
the type, but use them for exploring at the REPL; in real code you would let a protocol choose, as follows.

## Protocols: one operation, many types

A **protocol** names a group of operations that different types can each implement their own way:

```clojure
(defprotocol Reading
  (as-celsius [this])
  (describe [this]))
```

This defines the protocol and also two **functions**, `as-celsius` and `describe`, which dispatch on the *type of
their first argument*. Nothing implements them yet. You provide implementations by listing the protocol inside the
record definition, with each method written like a `defn` without the `defn`, and the object itself as the first
parameter (conventionally `this`):

```clojure
(defrecord Celsius [degrees]
  Reading
  (as-celsius [this] degrees)
  (describe [this] (str degrees " °C")))

(defrecord Fahrenheit [degrees]
  Reading
  (as-celsius [this] (/ (- degrees 32) 1.8))
  (describe [this] (str degrees " °F")))

(as-celsius (->Fahrenheit 212))     ; => 100.0
(describe (->Celsius 21.5))         ; => "21.5 °C"
```

Inside a method the record's fields are available by name. The calling code uses one function name, and the right
implementation is chosen by the value. That is **polymorphism**, and this is Clojure's tool for it when the choice
depends on a value's type.

## Adding behaviour afterwards

You can implement a protocol for a type **without touching its definition**, which is a real strength. A new
protocol can be applied to records written long ago, or even to built-in types such as numbers and strings, with
`extend-protocol`:

```clojure
(defprotocol Printable
  (label [this]))

(extend-protocol Printable
  String   (label [s] (str "text: " s))
  Long     (label [n] (str "number: " n))
  Celsius  (label [c] (str "temperature: " (:degrees c))))

(label "hi")      ; => "text: hi"
(label 42)        ; => "number: 42"
```

And for a one-off object, or a test stand-in, `reify` makes an anonymous implementation on the spot. It may
implement only part of the protocol, in which case calling a missing method throws an error:

```clojure
(def fake (reify Reading
            (as-celsius [this] 0.0)
            (describe [this] "a fake")))
```

## Compared with objects and multimethods

If you know object-oriented languages: records look like classes and protocols like interfaces. The differences
matter. Records are **immutable**, there is **no inheritance** between them, and a protocol can be added to a type at
any time, not only when the type is defined.

Compared with multimethods: a multimethod defines *one* operation and may dispatch on anything. A protocol bundles
*several* operations and dispatches on type only. If type is what you want, a protocol is the simpler tool.

## When to use them

Start without them. Use plain maps and functions, and move to a record if you want the type stated or need the speed,
and to a protocol when you need type-based polymorphism or an extension point for other people's code. Many
substantial Clojure programs use neither.

## Traps

- **Misspelled field names fail silently.** `(map->Celsius {:degres 20})` builds a record whose `degrees` is `nil`,
  plus a stray extra key. The same happens with `assoc`. Check your keys.
- **A protocol defines functions in your namespace.** Choose method names that do not clash with built-in functions
  (a method called `name` would replace `clojure.core/name`), and keep protocols that share names in separate
  namespaces.
- **`deftype`** is a more primitive sibling of `defrecord` with none of the map behaviour: you implement everything.
  You may never need it.

## deftype: a type that is not a map

`deftype` defines a type with fields, like `defrecord`, but the result is **not** a map: there is no keyword lookup, no
`assoc` and no map-style equality. You read its fields with `.-` and you implement protocols in the same way:

```clojure
(deftype Coin [cents])
(def c (->Coin 250))
(.-cents c)       ; => 250
(:cents c)        ; => nil
(map? c)          ; => false
```

Use `defrecord` for data about your domain, where acting like a map is a gift. Use `deftype` for low-level building blocks, such
as a new kind of collection, where map behaviour would get in the way. A `deftype` field may even be declared mutable, for the
rare case where you need it. `definterface` declares a plain Java interface, for when Java code has to call your type.

## Summary

`defrecord` gives a map a name and a fixed set of fields, and it stays a map. `defprotocol` names operations that
types implement in their own way, inside `defrecord`, afterwards with `extend-protocol`, or on the spot with
`reify`. Use them when a plain map stops being clear enough, not before.
