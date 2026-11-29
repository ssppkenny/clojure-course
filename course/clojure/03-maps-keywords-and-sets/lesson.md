---
id: clojure/maps-keywords-and-sets
title: Maps, Keywords, and Sets
source: original
requires: [clojure/vectors-and-lists]
---
Vectors and lists answer "what comes next?". Often the question is different: "what is the *size* of this
plant?" or "is this colour allowed?". For that you want to look things up by a name rather than by a position.
This lesson covers the **map** (a collection of named values), the **keyword** (the usual way to name them), and
the **set** (a collection that answers "is it in there?").

## Maps

A map pairs **keys** with **values**. It is written with curly braces, with the pairs one after another:

```clojure
{"name" "Fern" "light" "shade"}          ; string keys
{:name "Fern" :light :shade :height 40}  ; keyword keys: the usual style
```

You can look a value up in three ways, which all give the same answer:

```clojure
(def plant {:name "Fern" :light :shade :height 40})

(get plant :height)      ; => 40
(plant :height)          ; => 40      a map can be called like a function
(:height plant)          ; => 40      and so can a keyword
(:colour plant)          ; => nil     a missing key gives nil
(:colour plant "green")  ; => "green" an optional second argument is the default
```

The last form of the keyword call is the one you will write most often.

## Keywords

A **keyword** starts with a colon: `:name`, `:max-height`, `:in-stock?`. It is a small, fast value that stands for
itself, and it is used for **labels that belong to your program**: field names, options, states, categories.
Strings, by contrast, are for **data**: text that came from a person or a file. So the same map might hold
`{:name "Fern" ...}`: the *key* is a keyword and the *value* is a string.

Keywords are not strings: `:name` and `"name"` are different values, and `(plant "name")` finds nothing in the map
above. Because keywords are so common as keys, they can be called as functions that look themselves up, which is
the `(:height plant)` form you just saw.

## Changing a map without changing it

Maps are immutable, like vectors, so "changing" one means building a new one. Two functions do nearly all of it:

```clojure
(assoc plant :height 55)             ; a new map with :height replaced
(assoc plant :pot "clay" :height 55) ; add or replace several keys at once
(dissoc plant :light)                ; a new map without :light
(dissoc plant :nothing-here)         ; fine: missing keys are quietly ignored
```

Each of these returns a new map and leaves `plant` as it was. (As with `conj`, remember to keep the result.)
`assoc` even works on vectors, with an index as the key: `(assoc [10 20 30] 1 99)` gives `[10 99 30]`.

`keys` and `vals` give you the keys and the values of a map:

```clojure
(keys plant)     ; => (:name :light :height)   in some order
(vals plant)     ; => ("Fern" :shade 40)       in the matching order
```

Do not rely on the order of a map's entries. If you need keys in sorted order, `sorted-map` makes a map that
keeps them so.

## Sets

A **set** holds each value at most once, and answers membership questions. The literal is a map-style brace with a
`#` in front:

```clojure
(def allowed-colours #{:red :green :blue})

(contains? allowed-colours :red)     ; => true
(contains? allowed-colours :pink)    ; => false
(allowed-colours :green)             ; => :green    a set is also a function: it returns the value...
(allowed-colours :pink)              ; => nil       ...or nil if it is not a member
(conj allowed-colours :pink)         ; a bigger set
(disj allowed-colours :red)          ; a smaller set
```

Writing the same value twice in a set literal is an error, because it would be a duplicate. Like maps, sets
promise nothing about order.

## The traps

**`nil` is ambiguous.** A missing key gives `nil`, but a key that is present with the value `nil` also gives `nil`:

```clojure
(def pot {:size 20 :drainage nil})

(:drainage pot)                  ; => nil
(:material pot)                  ; => nil     the same answer, for a different reason
(contains? pot :drainage)        ; => true
(contains? pot :material)        ; => false
```

When the *presence* of a key matters, ask with `contains?`, not by testing the value. The same goes for sets, and
note that a set used as a function returns the member itself, so it is truthy *unless* the member is `nil` or
`false`.

**A map is also a sequence of pairs.** Functions such as `first` and `count` treat a map as a sequence of
`[key value]` pairs. Once you pass a map through sequence functions you get sequences back, not maps, so you can
no longer look things up by key. A later lesson comes back to this.

## Summary

- A map `{:k v ...}` is the Swiss army knife for describing "a thing with named parts", and keywords are its
  natural keys.
- Look values up with `(:k m)`, `(get m :k default)`, or by calling the map.
- `assoc` and `dissoc` return new maps. Nothing is modified.
- A set `#{...}` stores each value once; `contains?` tests membership and returns exactly `true` or `false`.
- Use `contains?`, not a `nil` check, when you need to know whether a key is there.

## New since the first edition: update-vals and update-keys

Clojure 1.11 added two functions for changing every value, or every key, of a map in one go:

```clojure
(update-vals {:tea 3 :milk 5} inc)       ; => {:tea 4, :milk 6}
(update-keys {:tea 3 :milk 5} name)      ; => {"tea" 3, "milk" 5}
```

Before they existed, people wrote this with `reduce-kv` or `into {}` and `map`. You will still meet that older style.
