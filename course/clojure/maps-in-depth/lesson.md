---
id: clojure/maps-in-depth
title: Maps: Every Operation
source: original
requires: [clojure/destructuring]
---
Most Clojure data is a map: a user, an order, a request, a game state, a row from a table. If you know every
operation on maps well, a large part of the language becomes easy. This lesson walks through **all** of them,
grouped by the job you want to do. Each function appears once, with one small example. Then the exercises make you
write the calls yourself, one function at a time, before they combine them.

The examples use two maps. Type them into the Scratchpad and try every line:

```clojure
(def inv {:screws 120 :nails 0 :glue 4})
(def user {:name "Ann"
           :profile {:age 30 :phone "555" :address {:city "Oslo"}}})
```

## First: where does the map go?

Most beginners' mistakes with maps are mistakes of **argument order**. There is one rule that covers nearly every
function, and a few named exceptions.

**Rule 1: when a function takes a map and gives back a changed map or a value from it, the map comes first.**

```clojure
(get inv :glue)            ; => 4
(assoc inv :glue 5)        ; => {:screws 120, :nails 0, :glue 5}
(dissoc inv :glue)         ; => {:screws 120, :nails 0}
(update inv :glue inc)     ; => {:screws 120, :nails 0, :glue 5}
(select-keys inv [:glue])  ; => {:glue 4}
(contains? inv :glue)      ; => true
```

**Rule 2: functions that walk through something and call *your* function on every piece (`map`, `filter`,
`reduce`, `reduce-kv`, `group-by`, `merge-with`) take the function first and the thing to walk last.**

```clojure
(map inc [1 2 3])                           ; => (2 3 4)
(reduce-kv (fn [sum k v] (+ sum v)) 0 inv)  ; => 124
(merge-with + {:a 1} {:a 5})                ; => {:a 6}
(group-by count ["a" "bb" "cc"])            ; => {1 ["a"], 2 ["bb" "cc"]}
```

**The exceptions to remember:** `zipmap` takes the keys and then the values. `into` takes the place to put things
into and then the things. `update-vals` and `update-keys` follow rule 1: the map first, then the function.

When you are unsure, ask: "am I *changing or reading one map*, or *walking* with a function?" The first puts the
map first. The second puts the function first. The Gym (`/gym`) has a deck of map cards that drills this.

## Making a map

```clojure
{:a 1 :b 2}                  ; => {:a 1, :b 2}  a literal
(hash-map :a 1 :b 2)         ; => {:a 1, :b 2}  the same, from a call
(zipmap [:a :b :c] [1 2 3])  ; => {:a 1, :b 2, :c 3}  keys, then values
; from a list of [key value] pairs
(into {} [[:x 1] [:y 2]])    ; => {:x 1, :y 2}
; count how often each thing occurs
(frequencies [:a :b :a])     ; => {:a 2, :b 1}
; sort things into groups
(group-by even? [1 2 3 4])   ; => {false [1 3], true [2 4]}
(sorted-map :b 2 :a 1)       ; => {:a 1, :b 2}  keeps its keys in order
(empty inv)                  ; => {}  an empty map of the same kind
```

A literal may not repeat a key: `{:a 1 :a 2}` is an error. `into {}` is the one you will use most: anything that
produces `[key value]` pairs can be poured into a map.

## Asking a map questions

```clojure
(get inv :glue)         ; => 4
(inv :glue)             ; => 4  a map is a function of its keys
; and a keyword is a function of a map. Most used.
(:glue inv)             ; => 4
(get inv :tape)         ; => nil  a missing key gives nil...
(get inv :tape :none)   ; => :none  ...or the default you give
(:tape inv 0)           ; => 0  the same with a keyword
(contains? inv :nails)  ; => true  is the KEY there?
; the whole entry, or nil if missing
(find inv :nails)       ; => [:nails 0]
(count inv)             ; => 3
(empty? {})             ; => true
(keys inv)              ; => (:screws :nails :glue)
(vals inv)              ; => (120 0 4)
(map? inv)              ; => true
```

Three things to keep in mind.

**`nil` is ambiguous.** `(get {:glue nil} :glue)` and `(get {} :glue)` both give `nil`. When you must tell "missing"
from "present with no value", use `contains?`, or `find`.

**A default only fills a missing key.** `(get {:glue nil} :glue 0)` is `nil`, not `0`, because the key is there.

**`nil` is a friend of maps.** Asking `nil` for a key gives `nil`, and writing to `nil` makes a new map. This is why
you can start building from nothing:

```clojure
(:a nil)          ; => nil
(get nil :a)      ; => nil
(assoc nil :a 1)  ; => {:a 1}
(count nil)       ; => 0
```

The one thing that does **not** work is calling `nil` as a function: `(nil :a)` throws an error. That is why people
write `(:a m)` and not `(m :a)` when `m` might be `nil`.

## Adding, replacing and removing

```clojure
; add a key
(assoc inv :tape 3)
; => {:screws 120, :nails 0, :glue 4, :tape 3}
; replace a value
(assoc inv :nails 50)              ; => {:screws 120, :nails 50, :glue 4}
; several pairs at once
(assoc inv :nails 50 :tape 3)
; => {:screws 120, :nails 50, :glue 4, :tape 3}
(dissoc inv :nails)                ; => {:screws 120, :glue 4}
; several keys at once
(dissoc inv :nails :glue)          ; => {:screws 120}
; a missing key is fine
(dissoc inv :nothing)              ; => {:screws 120, :nails 0, :glue 4}
; keys held in a vector
(apply dissoc inv [:nails :glue])  ; => {:screws 120}
; keep only these (missing ones are skipped)
(select-keys inv [:glue :tape])    ; => {:glue 4}
; add one [key value] pair
(conj inv [:tape 3])
; => {:screws 120, :nails 0, :glue 4, :tape 3}
; pour another map in
(into inv {:tape 3})
; => {:screws 120, :nails 0, :glue 4, :tape 3}
```

`assoc` and `dissoc` never change the map you pass in. They return a new one. If you forget to use the result,
nothing has happened.

`select-keys` and `dissoc` are opposites: one says what to **keep**, the other what to **remove**.

## Changing a value

`assoc` sets a value. When the new value depends on the old one, use `update`. It reads the old value, calls your
function with it, and stores the answer:

```clojure
(update inv :glue inc)   ; => {:screws 120, :nails 0, :glue 5}
(update inv :glue + 10)  ; => {:screws 120, :nails 0, :glue 14}
(update inv :glue - 1)   ; => {:screws 120, :nails 0, :glue 3}
```

Extra arguments go **after** the old value: `(update inv :glue - 1)` calls `(- 4 1)`, not `(- 1 4)`. This matters
for `-`, `/` and `conj`.

A missing key is the trap. The old value is `nil`, and most functions cannot work with `nil`:

```clojure
; (update inv :tape + 3)   throws an error: you cannot add 3 to nil
(update inv :tape (fnil + 0) 3)
; => {:screws 120, :nails 0, :glue 4, :tape 3}
((fnil + 0) nil 3)  ; => 3
```

`(fnil f default)` builds a version of `f` that uses `default` when its first argument is `nil`. It is the standard
way to start a counter or a list that does not exist yet:

```clojure
(update {} :seen (fnil conj []) :a)  ; => {:seen [:a]}
```

To change **every** value, or every key, use the two functions made for it:

```clojure
(update-vals inv inc)   ; => {:screws 121, :nails 1, :glue 5}
(update-keys inv name)  ; => {"screws" 120, "nails" 0, "glue" 4}
```

## Putting two maps together

```clojure
; the later map wins
(merge {:a 1 :b 2} {:b 20 :c 30})            ; => {:a 1, :b 20, :c 30}
; nil counts as an empty map
(merge nil {:a 1})                           ; => {:a 1}
; you decide what a clash gives
(merge-with + {:a 1 :b 2} {:b 20 :c 30})     ; => {:a 1, :b 22, :c 30}
(merge-with into {:a [1]} {:a [2]})          ; => {:a [1 2]}
; any number of maps
(apply merge-with + [{:a 1} {:a 2} {:a 3}])  ; => {:a 6}
```

`merge` is for **defaults and overrides**: `(merge defaults overrides)`. The order is the whole point, because the
last map has the last word. `merge-with` is for **combining numbers or collections**: totals, merged lists. Its
function is the first argument, and it is called only for keys that both maps have.

Neither of them looks inside nested maps. `(merge {:a {:x 1}} {:a {:y 2}})` gives `{:a {:y 2}}`: the whole inner map
is replaced. To merge one level deeper, give `merge-with` the function `merge`:

```clojure
(merge {:a {:x 1}} {:a {:y 2}})             ; => {:a {:y 2}}
(merge-with merge {:a {:x 1}} {:a {:y 2}})  ; => {:a {:x 1, :y 2}}
```

## Maps inside maps

The path functions take a **vector of keys** and follow it down. Each one is the plain function with `-in` added:

```clojure
(get-in user [:profile :address :city])              ; => "Oslo"
(get-in user [:profile :address :street] "unknown")  ; => "unknown"
; changes the age, keeps the rest
(assoc-in user [:profile :age] 31)
(update-in user [:profile :age] inc)                 ; the age plus one
; missing levels are created
(assoc-in {} [:a :b :c] 1)                           ; => {:a {:b {:c 1}}}
```

The argument order is the one you already know: the map first, then the path, then the new value (`assoc-in`) or
the function and its extra arguments (`update-in`). The path may contain vector positions too:

```clojure
(get-in {:items [{:n 1} {:n 2}]} [:items 1 :n])  ; => 2
(assoc-in {:items [{:n 1} {:n 2}]} [:items 1 :n] 99)
; => {:items [{:n 1} {:n 99}]}
```

There is no `dissoc-in`. To remove a key deep inside, use `update` or `update-in` with `dissoc` as the function:

```clojure
; the profile without :phone
(update user :profile dissoc :phone)
; the address without :city
(update-in user [:profile :address] dissoc :city)
```

Notice what the first one does when the map has no `:profile`: `(update {} :profile dissoc :phone)` is
`{:profile nil}`, a new key that was not there. If that can happen, check with `contains?` first.

## Going through a map

When you treat a map as a sequence, each item is a **pair** `[key value]`. All sequence functions work, and they
give you sequences back, not maps:

```clojure
(first inv)                                 ; => [:screws 120]
(key (first inv))                           ; => :screws
(val (first inv))                           ; => 120
(map (fn [[k v]] [k (* 2 v)]) inv)
; => ([:screws 240] [:nails 0] [:glue 8])
(map val inv)                               ; => (120 0 4)
(for [[k v] inv :when (pos? v)] k)          ; => (:screws :glue)
(sort-by val > inv)
; => ([:screws 120] [:glue 4] [:nails 0])
(apply max-key val inv)                     ; => [:screws 120]
(some (fn [[k v]] (when (zero? v) k)) inv)  ; => :nails
(every? pos? (vals inv))                    ; => false
(reduce + (vals inv))                       ; => 124
```

The `[[k v]]` in `(fn [[k v]] ...)` is destructuring: the one argument is a pair, and the inner brackets name its two
parts. You can also write `(fn [entry] ... (key entry) ... (val entry))`.

**To get a map back, pour the pairs into `{}` with `into`:**

```clojure
(into {} (map (fn [[k v]] [k (* 2 v)]) inv))
; => {:screws 240, :nails 0, :glue 8}
(into {} (filter (fn [[k v]] (pos? v)) inv))  ; => {:screws 120, :glue 4}
(into {} (remove (fn [[k v]] (pos? v)) inv))  ; => {:nails 0}
```

The second line is how you **filter a map**: there is no `filter-map` function. For the first, `update-vals` is
simpler. `reduce-kv` is the tool that walks a map without making pairs. It calls your function with the result so
far, a key and a value, and it also builds a map from scratch:

```clojure
(reduce-kv (fn [sum k v] (+ sum v)) 0 inv)  ; => 124
(reduce-kv (fn [m k v] (if (pos? v) (assoc m k v) m)) {} inv)
; => {:screws 120, :glue 4}
```

## Reshaping a map

```clojure
(require '[clojure.set :as set])
; old key to new key
(set/rename-keys {:fname "Ann" :age 30} {:fname :name})
; => {:name "Ann", :age 30}
(set/map-invert {:a 1 :b 2})  ; => {1 :a, 2 :b}  values become keys
(zipmap (keys inv) (map inc (vals inv)))
; => {:screws 121, :nails 1, :glue 5}
(into {} (map (juxt name identity)) [:a :b])
; => {"a" :a, "b" :b}
```

`rename-keys` ignores names that are not there and leaves all other keys alone. `map-invert` loses data when two
keys have the same value: only one of them survives, so use it when the values are unique.

The last line shows a common pattern: `(juxt f g)` makes a function that returns `[(f x) (g x)]`, which is exactly a
key-value pair, and `into {}` with a transformation (the "transducer" form) collects them.

## Lists of maps: the everyday case

Real data is usually a **sequence of maps**: orders, users, rows. A few functions turn it into a map you can use:

```clojure
(def orders [{:id 1 :customer "Ann" :total 12}
              {:id 2 :customer "Bo" :total 5}
              {:id 3 :customer "Ann" :total 8}])
(map :customer orders)
; => ("Ann" "Bo" "Ann")
; the orders from the smallest total
(sort-by :total orders)
(frequencies (map :customer orders))
; => {"Ann" 2, "Bo" 1}
; many orders under each customer
(get (group-by :customer orders) "Bo")
; => [{:id 2, :customer "Bo", :total 5}]
(count (get (group-by :customer orders) "Ann"))  ; => 2
(update-vals (group-by :customer orders) count)
; => {"Ann" 2, "Bo" 1}
; a map from id to the whole order: an INDEX
(zipmap (map :id orders) orders)
(get-in (zipmap (map :id orders) orders) [2 :customer])  ; => "Bo"
```

The index is how you avoid searching a long list again and again: build `(zipmap (map :id orders) orders)` once, then
`(get index 2)` is instant. Two functions to remember: `group-by` gives **many items per key**, `zipmap` with an id
gives **one item per key** (and if two items have the same key, the last one wins).

The tool for building a map as you go through a list is `reduce` with a map as the starting value. This counts
words without `frequencies`:

```clojure
(reduce (fn [counts w] (update counts w (fnil inc 0)))
        {}
        ["to" "be" "or" "not" "to" "be"])
; => {"to" 2, "be" 2, "or" 1, "not" 1}
```

Read it as: start with `{}`; for each word, add 1 to its count, where a missing count counts as 0. This
`reduce` + `update` + `fnil` shape is worth learning by heart.

## A map is a function

Because a map can be called, it can be handed to anything that wants a function:

```clojure
(def names {:r "red" :g "green" :b "blue"})
(map names [:r :g :x])             ; => ("red" "green" nil)
; keep drops the nils
(keep names [:r :g :x])            ; => ("red" "green")
; the first key that is found
(some names [:x :g :r])            ; => "green"
; with a default for the missing ones
(mapv #(get names % "?") [:r :x])  ; => ["red" "?"]
```

This makes a map a **lookup table**: you keep the table as data and use it wherever a function is expected.

## Keys do not have to be keywords

Any value can be a key. Keywords are the usual choice for fields, but you will also see strings (from files and
the web), numbers (ids), and vectors (positions on a grid):

```clojure
(get {"id" 7} "id")                     ; => 7
(get {[0 0] :wall [1 0] :floor} [1 0])  ; => :floor
(assoc {} [2 3] :tree)                  ; => {[2 3] :tree}
```

A key matches when it is equal to the stored one. Maps ignore the order of their entries when compared, and numbers
must be the same kind:

```clojure
(= {:a 1 :b 2} {:b 2 :a 1})  ; => true
(= {:a 1} {:a 1.0})          ; => false
(get {1 :one} 1.0)           ; => nil
```

## Order

A map makes no promise about the order of its entries. Small maps (up to eight entries) happen to keep the order you
wrote them, but do not depend on it. When you need order, say so: `sorted-map` keeps the keys sorted (see
*Collections in Depth*), or sort the entries when you need them, as with `sort-by` above.

## Which function do I use?

| I want to ... | I use |
|---|---|
| read a value | `(:k m)`, `(get m k default)` |
| know whether a key is there | `(contains? m k)` |
| read deep inside | `(get-in m [k1 k2] default)` |
| set a value | `(assoc m k v)`, deep: `(assoc-in m path v)` |
| change a value using the old one | `(update m k f args)`, deep: `(update-in m path f args)` |
| start a counter that may not exist | `(update m k (fnil + 0) n)` |
| remove keys | `(dissoc m k1 k2)` |
| keep only some keys | `(select-keys m [k1 k2])` |
| change all values / all keys | `(update-vals m f)`, `(update-keys m f)` |
| defaults and overrides | `(merge defaults overrides)` |
| add up two maps | `(merge-with + a b)` |
| rename keys / swap keys and values | `(set/rename-keys m {old new})`, `(set/map-invert m)` |
| filter or transform entries and get a map | `(into {} (filter pred) m)`, `(into {} (map f) m)` |
| walk the entries and build one result | `(reduce-kv f init m)` |
| build a map from a list | `(zipmap keys vals)`, `(group-by f xs)`, `(frequencies xs)` |
| use a map as a lookup table | `(map table keys)`, `(keep table keys)` |

## Summary

- The thing you read or change comes **first** (`get`, `assoc`, `update`, `merge`, `select-keys`); functions that
  walk with *your* function (`map`, `filter`, `reduce-kv`, `merge-with`, `group-by`) take the **function first**.
- `assoc`, `dissoc` and `update` return a new map. `-in` versions take a path of keys.
- Extra arguments of `update` go after the old value. Use `fnil` when the key may be missing.
- A map is a sequence of `[key value]` pairs: `into {}` turns pairs back into a map.
- `nil` means "missing" and also "no value": use `contains?` when the difference matters.
- A map is a function, so it works as a lookup table in `map`, `keep` and `some`.
