---
id: clojure/lazy-in-practice
title: Lazy Sequences: Patterns and Traps
source: original
requires: [clojure/lazy-sequences]
---
The first lesson on lazy sequences showed **what** they are. This one is about **using** them: which functions are
lazy, exactly when the work happens, the patterns that lazy sequences make easy, and the traps that cost people an
afternoon. The traps are not rare. Most of them have the same cause: *you wrote the code in one place, but it ran in
another, later, place.*

Try every line in the Scratchpad. Start with these lines:

```clojure
(require '[clojure.string :as str])
(def log (atom []))
(defn spy [x] (swap! log conj x) x)
```

`spy` records every value that passes through it in the atom `log`. It is how you will *see* when work happens.

## A lazy sequence is a recipe that remembers

A lazy sequence holds two things: **a recipe** for the next items, and **the items made so far**. Nothing is made
until someone reads. What is made is **kept**, so reading twice does the work once:

```clojure
(def s (map inc [1 2 3]))
(realized? s)                        ; => false
(first s)                            ; => 2
(realized? s)                        ; => true
```

Here the same thing with `spy`, on an endless source, so that you can see the items one at a time:

```clojure
(def squares (map (fn [x] (spy (* x x))) (iterate inc 1)))
@log                                 ; => []
(first squares)                      ; => 1
@log                                 ; => [1]
(nth squares 3)                      ; => 16
@log                                 ; => [1 4 9 16]
(nth squares 3)                      ; => 16
@log                                 ; => [1 4 9 16]
```

The first line only made the recipe. `(first squares)` did one step. `(nth squares 3)` did the three more steps.
The last `nth` did **no work**: the answer was already remembered.

## What is lazy, and what is not

A simple rule: a function that gives back a **sequence of the same size** or a **smaller piece** of it is usually
lazy. A function that gives back **one answer about all the items**, or a whole new collection, is eager: it has to
read everything.

| Lazy (returns a sequence, reads on demand) | Eager (reads everything now) |
|---|---|
| `map`, `filter`, `remove`, `keep`, `mapcat`, `for` | `reduce`, `max`, `min` |
| `take`, `take-while`, `drop`, `drop-while` | `count`, `last`, `sort`, `reverse` |
| `concat`, `lazy-cat`, `interleave`, `interpose` | `vec`, `set`, `into`, `mapv`, `filterv` |
| `partition`, `partition-all`, `partition-by` | `frequencies`, `group-by` |
| `iterate`, `repeat`, `cycle`, `repeatedly`, `range` | `doall`, `dorun`, `doseq`, `run!` |
| `reductions`, `distinct`, `tree-seq`, `line-seq`, `re-seq` | `(str ...)`, `(apply str ...)` |

Some eager functions stop **early**, and they work on endless sequences: `first`, `nth`, `some`, `every?`,
`not-any?`. `(first (filter even? (iterate inc 1)))` reads only as far as the first match.

```clojure
(first (filter #(> % 1000) (iterate #(* 2 %) 1)))   ; => 1024
(some #(when (> % 50) %) (map #(* % %) (range)))    ; => 64
```

## Chunking: sometimes more work than you asked for

Lazy sequences made from a **vector** or a **range** do not work one item at a time. They work in **chunks** of
32 items, because that is faster. So asking for one item may compute 32:

```clojure
(reset! log [])
(def chunky (map spy (range 100)))
(first chunky)                       ; => 0
(count @log)                         ; => 32
(reset! log [])
(def single (map spy (iterate inc 0)))
(first single)                       ; => 0
(count @log)                         ; => 1
```

`range` and vectors are chunked. `iterate`, `repeat`, `cycle` and `lazy-seq` that you write yourself are **not**.
Most of the time this does not matter. It matters when the function in `map` has a **side effect** or is **very
slow**: 32 calls happen where you expected one. Two ways out. Do not put the side effect in `map` at all (see
"Forcing" below). Or start from a source that is not chunked, such as `(iterate inc 0)` in place of `(range)`.

## Forcing: making the work happen now

Sometimes you want the work done at a certain moment. There are four tools, for four different wishes:

| I want ... | Use |
|---|---|
| the **effects** to happen, and I do not need a result | `doseq` or `run!` |
| the **values** as a vector, now | `mapv`, `filterv`, or `vec` |
| the **same lazy sequence**, but fully computed | `doall` |
| to run a lazy sequence only for its effects | `dorun` |

```clojure
(reset! log [])
(doseq [x [1 2 3]] (spy x))          ; => nil
@log                                 ; => [1 2 3]
(reset! log [])
(run! spy [4 5])                     ; => nil
@log                                 ; => [4 5]
(mapv inc [1 2 3])                   ; => [2 3 4]
(count (doall (map spy [6 7])))      ; => 2
```

`doseq` is the right choice for effects: it says, in its name, that you run the body for its effect. `(map spy xs)`
on its own is a **bug** in a program: nothing runs. (In the REPL it seems to work, because printing the result
forces it.)

## Patterns

### Generate and take

Describe the endless thing, then cut the part you need. The functions that generate are `iterate` (each item from
the one before), `repeatedly` (call a function again and again), `repeat`, `cycle` and `range`:

```clojure
(take 5 (iterate #(* 3 %) 1))                  ; => (1 3 9 27 81)
(take 4 (cycle [:red :green]))
; => (:red :green :red :green)
(count (take 3 (repeatedly #(rand-int 10))))   ; => 3
```

### Find the first match

`(first (filter pred xs))` is the lazy search: it stops at the first match. It works on a huge or endless `xs`,
and when there is no match in a finite `xs` it gives `nil`:

```clojure
(first (filter even? [1 3 5 6 7]))             ; => 6
(first (filter neg? [1 2 3]))                  ; => nil
```

### Simulate: the next state from the last one

`iterate` is the lazy loop. Give it a function from one state to the next. Then `take-while` stops the loop,
`nth` jumps to step `n`, and `first` with `drop-while` waits for a condition:

```clojure
(defn collatz [n] (if (even? n) (/ n 2) (inc (* 3 n))))
(take-while #(not= 1 %) (iterate collatz 6))   ; => (6 3 10 5 16 8 4 2)
(nth (iterate collatz 6) 5)                    ; => 8
(count (take-while #(not= 1 %) (iterate collatz 27)))   ; => 111
```

The state may be a map, and the function any function of it: this is how you run a game, a queue, or a bank
account forward for 100 steps, with no loop and no mutation. `(nth (iterate step state) 100)` is the state after
100 steps.

### Running totals: reductions

`reduce` gives only the **last** answer. `reductions` gives **every step on the way**, lazily:

```clojure
(reductions + [1 2 3 4])                       ; => (1 3 6 10)
(reductions + 100 [1 2 3])                     ; => (100 101 103 106)
(reductions + [])                              ; => (0)
```

Notice the last line. With an empty input you still get one item, the start value. Use it for running totals,
balances, and "on which day did the total pass 100?".

```clojure
(first (keep-indexed (fn [i t] (when (>= t 100) i))
                     (reductions + (repeat 30))))
; => 3
```

### Look at neighbours: sliding windows

`(partition n 1 xs)` gives every window of `n` neighbours. A window of two is a pair of neighbours:

```clojure
(partition 3 1 [1 2 3 4 5])
; => ((1 2 3) (2 3 4) (3 4 5))
(map - (rest [1 4 9 16]) [1 4 9 16])           ; => (3 5 7)
(map #(/ (reduce + %) 3.0) (partition 3 1 [1 2 3 4 5]))
; => (2.0 3.0 4.0)
```

`(map f (rest xs) xs)` applies `f` to each item and the one before it. It is the shortest way to write "the
difference to the last value". Windows of 3 give a moving average.

### Fold over a tree: tree-seq

`tree-seq` walks a nested structure in order, lazily. It takes three things: a test for "can this have children?",
a function that gives the children, and the root:

```clojure
(tree-seq vector? seq [1 [2 [3]] 4])
; => ([1 [2 [3]] 4] 1 [2 [3]] 2 [3] 3 4)
(filter number? (tree-seq vector? seq [1 [2 [3]] 4]))   ; => (1 2 3 4)
```

It gives **every node**, the branches too. Filter for the ones you want. It is how you flatten a nested vector,
or find all values of some kind in a deep structure.

### A sequence defined by itself

A lazy sequence can be defined in terms of its own earlier items, because nothing is computed until it is read.
`lazy-cat` is `concat` that does not evaluate its arguments until needed:

```clojure
(def fibs (lazy-cat [0 1] (map + fibs (rest fibs))))
(take 10 fibs)
; => (0 1 1 2 3 5 8 13 21 34)
```

Read it as: the list starts with 0 and 1, and every next item is the sum of the item and the one after it, taken
from the list itself. It is neat, but see "Holding on to the head" below before using a `def` like this for big
numbers of items.

### Pull from a source in pages

Your data lives behind a function that gives it **one page at a time**, and an empty page at the end. You want a
simple lazy sequence of all the rows, that only fetches a page when the reader gets that far. Write it with
`lazy-seq` and `concat`: the rows of this page, and then, lazily, the rows of the next:

```clojure
(defn all-rows
  ([fetch] (all-rows fetch 0))
  ([fetch page]
   (lazy-seq
     (let [rows (fetch page)]
       (when (seq rows)
         (concat rows (all-rows fetch (inc page))))))))
(def pages [[1 2 3] [4 5 6] [7]])
(def fetch (fn [n] (spy n) (get pages n [])))
(reset! log [])
(take 4 (all-rows fetch))                      ; => (1 2 3 4)
@log                                           ; => [0 1]
```

Taking four rows fetched only the pages 0 and 1. A page is fetched only when the reader needs a row of it. The
trick is `(concat rows (all-rows ...))`: the recursive call is inside `lazy-seq`, so it waits.

Be careful not to write `(mapcat fetch (range))`. It looks the same, but `range` is chunked, so it would fetch 32
pages at the first read.

## Traps

### Errors come late, and in the wrong place

An exception inside `map` is thrown **when the item is read**, not where you wrote the `map`. A `try` around the
`map` catches nothing:

```clojure
(def r (try (map #(/ 1 %) [0]) (catch ArithmeticException e :caught)))
(try (first r) (catch ArithmeticException e :boom))   ; => :boom
```

`r` is a lazy sequence. The `try` ended long before the division was done. The fix: force the result **inside**
the `try` (`mapv`, `doall`), or put the `try` **inside the function** you map:

```clojure
(mapv (fn [x] (try (/ 1 x) (catch ArithmeticException e :zero))) [1 2 0])
; => [1 1/2 :zero]
```

### Bindings are gone when the sequence is read

A `binding` of a dynamic var lasts only while its body runs. A lazy sequence returned from the body is read
**after** the body has ended, so it sees the old value:

```clojure
(def ^:dynamic *scale* 1)
(def late (binding [*scale* 10] (map #(* % *scale*) [1 2])))
(vec late)                                     ; => [1 2]
(binding [*scale* 10] (mapv #(* % *scale*) [1 2]))   ; => [10 20]
```

The same happens with `with-redefs`, and with any "current context" such as an open connection or a timer. The
fix is the same: force the sequence inside.

### The file is closed before the lines are read

`line-seq` is lazy. `with-open` closes the reader when its body ends. If the body returns the lazy sequence, you read
from a closed reader:

```clojure
(defn lines [text] (java.io.BufferedReader. (java.io.StringReader. text)))
(def bad (with-open [r (lines "a\nb\nc")] (line-seq r)))
(try (doall bad) (catch java.io.IOException e :closed))    ; => :closed
(with-open [r (lines "a\nb\nc")] (doall (line-seq r)))
; => ("a" "b" "c")
```

Always **finish reading inside `with-open`**: wrap the sequence in `doall`, or use `vec` or `into`.

### Holding on to the head

If a **name** refers to the start of a sequence, every item that you read stays in memory for ever. A `def` of an
endless sequence is exactly that:

```clojure
; every item you read is kept
(def naturals (iterate inc 0))
; a fresh one each time; the old ones can go
(defn naturals-fn [] (iterate inc 0))
(nth (naturals-fn) 1000)                       ; => 1000
```

For a small `def` such as `fibs` above it is fine. For a million items it is a memory leak. Make a **function** that
returns the sequence, or make it inside the function that uses it.

### Things that look done and are not

- `(map println xs)` in a function that returns something else: the printing never happens.
- A lazy sequence passed to another thread or stored in an atom: it runs when someone reads it, maybe there.
- `(count (map f xs))` does all the work of `map`, only to throw the values away. `(count xs)` is enough if `f`
  does not matter.
- `(def x (map ...))` at the top of a file: the work happens when the first code reads `x`, in the middle of something
  else. If it throws, the stack trace points at the reader.

## When to use lazy sequences

| Situation | Choose |
|---|---|
| The data is huge or endless, and you need a part | lazy: `take`, `first`, `take-while` |
| You search for the first thing that fits | `(first (filter ...))` |
| You simulate steps forward | `iterate` |
| You need running totals or windows | `reductions`, `partition` |
| The function has side effects | eager: `doseq`, `run!`, `mapv` |
| The result is used after a `binding`, `with-open` or `try` ends | eager: force it **inside** |
| The data is small and you use all of it | anything; `mapv` is the plainest |
| A long chain of steps, and you want to avoid the intermediate sequences | transducers (see the lesson on them) |

## Summary

- A lazy sequence is a **recipe plus a memory**: it computes on demand and remembers.
- Functions that return sequences are lazy. Functions that return one answer (`reduce`, `count`, `last`) or a new
  collection (`vec`, `into`, `group-by`) are eager. `first`, `nth` and `some` stop early.
- `range` and vectors are read in **chunks of 32**. `iterate`, `repeat` and your own `lazy-seq` are not.
- Force on purpose: `doseq` or `run!` for effects, `mapv` or `doall` for values. Never rely on a REPL printing to
  do it.
- Patterns: generate and take, `(first (filter ...))`, `iterate` for simulation, `reductions` for totals,
  `partition n 1` for windows, `tree-seq` for trees, `lazy-seq` and `concat` for pages.
- Traps: errors arrive late, `binding` is gone, `with-open` closes first, a `def` holds the head. They all have one
  cure: force the sequence at the place where its context still exists.
