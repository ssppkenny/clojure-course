---
id: clojure/collections
title: Collections in Depth
source: original
requires: [clojure/sequences]
---
You already know the four collection literals: vectors, lists, maps and sets. This lesson looks at each one more closely,
adds two collections without a literal syntax (queues and the sorted collections), and covers the map and grouping functions
that come up in almost every real program. The theme throughout is **choosing the collection that fits the job**: once
you do, the code tends to get shorter.

## Which collection when

| You need to ... | Reach for |
|---|---|
| keep things in order and get them by position | a vector |
| add and take at the end, like a stack of plates | a vector with `conj`, `peek`, `pop` |
| add at the back and take from the front, like a checkout line | a queue |
| ask "is this one of them?" | a set |
| look values up by a key | a map |
| keep keys or items in sorted order | `sorted-map`, `sorted-set` |

## Vectors as stacks

`conj` adds to the end of a vector. `peek` looks at the last item, and `pop` returns the vector without it. All three are
fast, whatever the size of the vector:

```clojure
(def history [:open :type :save])
(peek history)            ; => :save
(pop history)             ; => [:open :type]
(conj history :close)     ; => [:open :type :save :close]
```

On a list the same functions work at the **front**, because that is where a list grows:

```clojure
(peek '(1 2 3))           ; => 1
(pop '(1 2 3))            ; => (2 3)
```

Prefer `peek` to `last` for a vector: `last` walks through every item to find the end, and `peek` goes straight there.
Popping an empty vector is an error, so check with `empty?` first if it can happen:

```clojure
(pop [])                  ; throws IllegalStateException
```

`subvec` gives you a slice of a vector. It shares the original's storage instead of copying it, so it is fast even for
long vectors. The other side of that is that it keeps the whole original vector in memory:

```clojure
(def days [:mon :tue :wed :thu :fri :sat :sun])
(subvec days 0 5)         ; => [:mon :tue :wed :thu :fri]
(subvec days 5)           ; => [:sat :sun]
```

## Queues

A queue takes items in at the back and gives them out at the front, first come, first served. Clojure has a persistent
queue but no literal for it. You start from the empty queue and `conj` onto it:

```clojure
(def line (conj clojure.lang.PersistentQueue/EMPTY "Ana" "Bo" "Cy"))
(peek line)               ; => "Ana"
(seq (pop line))          ; => ("Bo" "Cy")
(seq (conj line "Dee"))   ; => ("Ana" "Bo" "Cy" "Dee")
```

A queue prints as an unhelpful `#object[...]`, so call `seq` on it to see what is inside. And use `pop`, not `rest`, to
remove the front item: `rest` gives back a plain sequence, and it is no longer a queue that you can `conj` onto at the back.

## Sets

A set holds each value at most once and answers membership questions quickly. `clojure.set` has the operations you know
from mathematics (the order in which a set prints may differ from what is shown here):

```clojure
(require '[clojure.set :as set])
(set/union #{:tea :milk} #{:milk :bread})          ; => #{:tea :milk :bread}
(set/intersection #{:tea :milk} #{:milk :bread})   ; => #{:milk}
(set/difference #{:tea :milk} #{:milk :bread})     ; => #{:tea}
```

`sorted-set` keeps its items in order:

```clojure
(sorted-set 3 1 2)                            ; => #{1 2 3}
(into (sorted-set) ["pear" "apple" "fig"])    ; => #{"apple" "fig" "pear"}
```

### The contains? trap

`contains?` asks whether a collection has a **key**. For sets and maps that is what you expect. For a vector, the keys are
the **positions**, so `contains?` answers a different question from the one you meant:

```clojure
(contains? #{"red" "blue"} "red")   ; => true
(contains? ["red" "blue"] "red")    ; => false
(contains? ["red" "blue"] 1)        ; => true
```

The last one is true because the vector has a position 1. To ask whether a vector holds a value, use a set instead, or
`(some #{"red"} colours)`.

## More tools for maps

`merge` combines maps, with the later ones winning. `merge-with` lets you decide what happens when both have the key.
`select-keys` keeps only some keys, and `zipmap` builds a map from a sequence of keys and a sequence of values:

```clojure
(def stock {:tea 4 :milk 2})
(merge stock {:milk 6 :bread 1})            ; => {:tea 4, :milk 6, :bread 1}
(merge-with + stock {:milk 6 :bread 1})     ; => {:tea 4, :milk 8, :bread 1}
(select-keys stock [:tea :coffee])          ; => {:tea 4}
(zipmap [:a :b :c] [1 2 3])                 ; => {:a 1, :b 2, :c 3}
(into {} [[:x 1] [:y 2]])                   ; => {:x 1, :y 2}
```

For nested maps, `get-in` follows a path of keys, with an optional default for when the path doesn't lead anywhere:

```clojure
(get-in {:user {:address {:city "Oslo"}}} [:user :address :city])   ; => "Oslo"
(get-in {} [:user :address :city] "unknown")                         ; => "unknown"
```

### Sorted maps

An ordinary map makes no promise about the order of its keys. (Small maps happen to keep the order in which you added
the keys, but that stops once they grow past eight entries, so never rely on it.) When order matters, use a sorted map. It
also lets you ask for a range of keys with `subseq`:

```clojure
(def built (sorted-map 2003 "bridge" 1998 "tower" 2010 "park"))
built                          ; => {1998 "tower", 2003 "bridge", 2010 "park"}
(first built)                  ; => [1998 "tower"]
(subseq built >= 2000)         ; => ([2003 "bridge"] [2010 "park"])
(sorted-map-by > 1 :a 3 :c 2 :b)   ; => {3 :c, 2 :b, 1 :a}
```

`sorted-map-by` takes a comparison function, here `>` for largest first.

## Counting and grouping

`frequencies` counts how often each value occurs. `group-by` sorts items into a map of groups, using a function to choose
each item's group, and keeps the original order inside each group:

```clojure
(frequencies ["tea" "milk" "tea" "tea"])               ; => {"tea" 3, "milk" 1}
(group-by count ["fig" "kiwi" "plum" "date" "pear"])   ; => {3 ["fig"], 4 ["kiwi" "plum" "date" "pear"]}
```

Group first, then summarize each group. `update-vals` (Clojure 1.11) is made for the second step:

```clojure
(def orders [{:customer "Ana" :total 12} {:customer "Bo" :total 5} {:customer "Ana" :total 8}])
(update-vals (group-by :customer orders) count)   ; => {"Ana" 2, "Bo" 1}
```

## Your own collection type

Clojure's collection functions don't care about concrete types. They work through a small set of Java interfaces, and a type
of your own that implements them works with the same functions. A few predicates ask which of these abilities a
collection has:

```clojure
(counted? [1 2])            ; => true
(counted? (map inc [1 2]))  ; => false
(associative? [1 2])        ; => true
(associative? '(1 2))       ; => false
(reversible? [1 2])         ; => true
(sorted? (sorted-map))      ; => true
```

`counted?` means that `count` is instant. A lazy sequence has to be walked to be counted, so it isn't. The interfaces
behind the most common functions are:

| Function | Interface | Method |
|---|---|---|
| `count` | `clojure.lang.Counted` | `count` |
| `nth` | `clojure.lang.Indexed` | `nth`, with and without a default |
| `get`, keyword lookup | `clojure.lang.ILookup` | `valAt`, with and without a default |
| `seq` (and so `map`, `filter`, `first`, ...) | `clojure.lang.Seqable` | `seq` |

Here is a countdown that stores only its starting number, but looks like the sequence of numbers down to 1:

```clojure
(deftype Countdown [n]
  clojure.lang.Counted
  (count [_] n)
  clojure.lang.Indexed
  (nth [_ i] (if (< -1 i n) (- n i) (throw (IndexOutOfBoundsException.))))
  (nth [_ i not-found] (if (< -1 i n) (- n i) not-found))
  clojure.lang.Seqable
  (seq [_] (seq (range n 0 -1))))

(def c (->Countdown 3))
(count c)            ; => 3
(nth c 0)            ; => 3
(seq c)              ; => (3 2 1)
(map inc c)          ; => (4 3 2)
(let [[a b] c] [a b])   ; => [3 2]
```

Destructuring works because it uses `nth`. Build a type like this only when the built-in collections really don't fit,
for example when the values can be computed instead of stored.

## Summary

Vectors double as stacks (`peek`, `pop`) and slice cheaply with `subvec`. Queues start from
`clojure.lang.PersistentQueue/EMPTY`. Sets answer membership and, with `clojure.set`, combine. Sorted maps and sets keep
order. `contains?` is about keys, not values. Maps have `merge`, `merge-with`, `select-keys`, `zipmap` and `get-in`, and
`frequencies` and `group-by` are where most reports start.
