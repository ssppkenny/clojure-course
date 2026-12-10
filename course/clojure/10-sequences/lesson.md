---
id: clojure/sequences
title: Sequences
source: original
requires: [clojure/namespaces]
---
Clojure has vectors, lists, maps, sets and strings, each good at something different, yet a great deal of Clojure
code never mentions which one it is dealing with. That is possible because of one idea, the **sequence**: a single
way of reading *any* collection, one item at a time. A large part of the standard library is written against
sequences, so once you know the idea and its handful of functions, you can process almost any data with the same
few tools.

## One interface for everything

A sequence supports three operations: ask for the **first** item, ask for **everything else**, and **build** a
longer sequence by adding an item at the front.

```clojure
(first [10 20 30])       ; => 10
(rest [10 20 30])        ; => (20 30)
(cons 5 [10 20 30])      ; => (5 10 20 30)
```

(`next` is like `rest`, except that it returns `nil` instead of an empty sequence when nothing is left.) The
function `seq` turns any collection into a sequence, which is why `first`, `rest`, `count` and friends work on
vectors, lists, maps, sets and even strings:

```clojure
(seq [1 2 3])                ; => (1 2 3)
(seq {:a 1 :b 2})            ; => ([:a 1] [:b 2])     a map becomes a sequence of pairs
(seq "abc")                  ; => (\a \b \c)          a string becomes characters
(seq [])                     ; => nil                 note: empty gives nil
```

That last line gives a very useful idiom: `(seq coll)` is truthy exactly when `coll` has something in it, so
`(when (seq coll) ...)` is the usual "if not empty" test. (Don't test whether `(first coll)` is `nil` instead, since
a collection can contain `nil`: `[nil nil]` is not empty.)

To see how little it takes, here is `count` written from nothing but those operations:

```clojure
(defn my-count [coll]
  (loop [n 0, s (seq coll)]
    (if s
      (recur (inc n) (next s))
      n)))
```

There is no case for vectors or for maps. The sequence interface hides the difference.

## A library that works on everything

Because they all speak sequences, the standard functions work on any collection and return a sequence:

```clojure
(sort [3 1 2])                         ; => (1 2 3)
(reverse [1 2 3])                      ; => (3 2 1)
(take 2 [10 20 30])                    ; => (10 20)
(drop 2 [10 20 30])                    ; => (30)
(partition 2 [1 2 3 4])                ; => ((1 2) (3 4))     groups of two
(interleave [:a :b] [1 2])             ; => (:a 1 :b 2)
(interpose ", " ["x" "y" "z"])         ; => ("x" ", " "y" ", " "z")
(sort-by count ["ccc" "a" "bb"])       ; => ("a" "bb" "ccc")  sort by a computed key
```

## Doing something with each item

The big idea is to combine these with function values. The three workhorses:

**`filter`** keeps the items that pass a test, and `remove` keeps those that do not:

```clojure
(filter even? [1 2 3 4 5 6])           ; => (2 4 6)
(filter #(> (count %) 4) ["tea" "coffee" "milk" "juice"])   ; => ("coffee" "juice")
```

**`some`** asks "is there any item that passes?", and returns the *first truthy result* of the test, or `nil`:

```clojure
(some even? [1 3 4 5])        ; => true
(some even? [1 3 5])          ; => nil
(some #{:red :blue} [:green :blue])   ; => :blue    a set works as the test
```

**`map`** transforms every item:

```clojure
(map inc [1 2 3])                       ; => (2 3 4)
(map :name [{:name "Ana"} {:name "Bo"}])    ; => ("Ana" "Bo")      a keyword is a fine function
(map + [1 2 3] [10 20 30])              ; => (11 22 33)         several collections, taken in step
(map (comp count :name) [{:name "Ana"}])   ; => (3)    comp chains functions: first :name, then count
```

`for` is a second way to write a transformation, with a loop-like look, `(for [x [1 2 3]] (* x x))`, but it also
produces a new sequence rather than looping for effect, and `map` is by far the more common choice.

**`reduce`** combines all the items into **one** value. It calls your function with the result so far and the next
item:

```clojure
(reduce + 0 [1 2 3 4])                  ; => 10     start at 0, add each
(reduce + [1 2 3 4])                    ; => 10     without a start value, the first item is used
(reduce max [3 9 4])                    ; => 9
(reduce (fn [longest w] (if (> (count w) (count longest)) w longest)) ["a" "ccc" "bb"])   ; => "ccc"
```

## Chaining steps

Real jobs are a pipeline of these steps. Written as nested calls they read inside-out:

```clojure
(apply str (interpose ", " (map :name (take 3 (reverse (sort-by :score players))))))
```

The threading macro `->>` lets you write the same thing in the order it happens, passing each result as the **last**
argument of the next step:

```clojure
(->> players
     (sort-by :score)
     reverse
     (take 3)
     (map :name)
     (interpose ", ")
     (apply str))
```

Its sibling `->` passes the result as the **first** argument instead, which suits functions such as `assoc` and
`update`. Both are just rewrites of the nested form, with no runtime cost.

## Other sources of sequences

Plenty of things besides collections can be read as sequences. `line-seq` reads the lines of a file, and a regular
expression literal `#"..."` with `re-seq` returns every match in a string:

```clojure
(re-seq #"\d+" "ab12cd345")        ; => ("12" "345")
(re-seq #"\w+" "tea, milk & jam")  ; => ("tea" "milk" "jam")
```

## Traps

- **If you process a collection one item at a time with `loop` and `recur`, there is probably a function for it.**
  Spend some time browsing the sequence functions; they are what you will use all day.
- **A sequence is not the collection it came from.** `(seq {:a 1})` gives pairs; you can no longer look a key up in
  it, and `(rest some-map)` is a sequence, not a map. Functions that always return sequences include `rest`,
  `cons`, `map`, `filter`.
- **`conj` is different:** it returns the *same kind* of collection it was given, adding in the cheapest place.
  `cons` always returns a sequence. When you need to stay a vector or a map, use `conj` (or `into`, or `vec`).

## More ways to cut a sequence

`take` and `drop` count items. Their relatives decide by looking at the items:

```clojure
(take-while pos? [3 2 0 4 5])     ; => (3 2)
(drop-while pos? [3 2 0 4 5])     ; => (0 4 5)
(split-with pos? [3 2 0 4 5])     ; => [(3 2) (0 4 5)]
(split-at 2 [:a :b :c])           ; => [(:a :b) (:c)]
```

`partition-by` starts a new group every time a function's result changes, which finds runs of similar items:

```clojure
(partition-by even? [1 3 2 4 5])  ; => ((1 3) (2 4) (5))
```

`distinct` drops every repeat, wherever it is. `dedupe` only drops a repeat that comes **straight after** the same value,
which is what you want for readings that only matter when they change:

```clojure
(distinct [1 2 1 3 2])            ; => (1 2 3)
(dedupe [:on :on :off :off :on])  ; => (:on :off :on)
```

`keep` is `map` that throws away `nil` results, and `reduce-kv` reduces over a map's keys and values without taking
the entries apart yourself:

```clojure
(keep #(when (odd? %) (* % 10)) [1 2 3])               ; => (10 30)
(reduce-kv (fn [m k v] (assoc m v k)) {} {:a 1 :b 2})   ; => {1 :a, 2 :b}
```

## Sorting your way

`sort-by` takes an optional comparison function. To sort largest first, swap the arguments of `compare`. To sort by
several keys, sort by a vector made with `juxt`, because vectors compare item by item:

```clojure
(sort-by :age #(compare %2 %1) [{:age 1} {:age 3} {:age 2}])   ; => ({:age 3} {:age 2} {:age 1})

(sort-by (juxt :city :name)
         [{:name "Bo" :city "Rome"} {:name "Ana" :city "Rome"} {:name "Cy" :city "Oslo"}])
;; => ({:name "Cy", :city "Oslo"} {:name "Ana", :city "Rome"} {:name "Bo", :city "Rome"})
```

The same comparison functions work with `sorted-set-by` and `sorted-map-by`. A comparator that says two items are equal
makes the sorted set keep only one of them, so include a tie-breaker:

```clojure
(sorted-set-by (fn [a b] (compare [(count a) a] [(count b) b])) "ccc" "a" "bb" "aa")
;; => #{"a" "aa" "bb" "ccc"}
```

## Three ways to look something up

```clojure
(def planet {:name "Mars" :moons 2})
(get planet :name)     ; => "Mars"
(planet :name)         ; => "Mars"
(:name planet)         ; => "Mars"
```

All three work. Clojure programmers use the keyword form, `(:name planet)`, for entities: it reads well and passes nicely
to `map` and `sort-by`. Calling the map itself, `(planet :name)`, suits a fixed lookup table, but it throws if the map is
`nil`. When the key is not a keyword, or the collection might be `nil`, use `get`, which never throws.

## Regular expressions, more closely

`re-find` returns the first match anywhere in a string. `re-matches` only succeeds if the pattern matches the **whole**
string. When the pattern has groups in parentheses, both return a vector: the whole match first, then each group:

```clojure
(re-find #"\d+" "order 66 shipped")         ; => "66"
(re-matches #"\d+" "order 66")              ; => nil
(re-matches #"(\d+):(\d+)" "12:30")         ; => ["12:30" "12" "30"]
```

## More threading macros

`->` and `->>` thread a value through every step. Three relatives handle the cases they can't. `cond->` applies a step only
when its test is true, which is handy for building a value bit by bit:

```clojure
(def order {:total 120 :member true})

(cond-> order
  (> (:total order) 100) (assoc :free-shipping true)
  (:member order)        (update :total - 10)
  (:coupon order)        (assoc :coupon-used true))   ; => {:total 110, :member true, :free-shipping true}
```

The tests look at the original `order`, not at the value being built. `some->` stops as soon as a step returns `nil`, instead
of passing `nil` on to the next step:

```clojure
(some-> {:address {:city "oslo"}} :address :city clojure.string/upper-case)   ; => "OSLO"
(some-> {:name "Bo"} :address :city clojure.string/upper-case)                ; => nil
```

`as->` gives the threaded value a name, so that each step can put it wherever it needs to go:

```clojure
(as-> "a,b,c" s
  (clojure.string/split s #",")
  (count s)
  (str "items: " s))           ; => "items: 3"
```

## Summary

Any collection can be read as a sequence with `first`, `rest` and `cons`. The library (`filter`, `map`, `reduce`,
`some`, `sort-by`, `take`, ...) works on all of them, and `->>` lets you read a pipeline from top to bottom. Remember
that results are sequences, so convert back (`vec`, `into`) when you need a specific collection again.
