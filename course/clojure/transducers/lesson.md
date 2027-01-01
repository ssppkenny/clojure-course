---
id: clojure/transducers
title: Transducers: One Pipeline, Many Uses
source: original
requires: [clojure/maps-in-depth]
---
You already build pipelines of steps: keep some items, change the rest, add them up. This lesson is about a
different way to write the **same** pipeline, so that you can write it once and run it on many things: a vector, a
file read line by line, an endless sequence, a channel. It also lets you choose the **result**: a vector, a set, a
map, a number, a string. The tool is called a **transducer**. It sounds hard, but a transducer is only one idea, and
after this lesson you will know when to reach for it.

Try every line in the Scratchpad. Start with these lines:

```clojure
(require '[clojure.string :as str])
(def orders [{:id 1 :paid? true  :total 12 :items [:tea :jam]}
             {:id 2 :paid? false :total 5  :items [:tea]}
             {:id 3 :paid? true  :total 8  :items [:bread :tea]}])
```

## Why transducers? The motivation

Here is a normal pipeline. It adds up the paid orders:

```clojure
(->> orders (filter :paid?) (map :total) (reduce +))  ; => 20
```

This is good code. **For a small collection and a pipeline used in one place, it is just as good as a transducer,
and simpler. Keep using it.** That is most everyday code, and nobody will think less of it.

A transducer helps in **three situations**. Here they are as stories. Each one is explained with numbers and code
further down.

### Story 1: the data is big, and the pipeline runs a lot

You process ten million log lines, with six steps, inside a server that does this all day. A chain makes a new lazy
sequence for every step. A transducer hands each item through all the steps directly. In our measurements (10 million
numbers, 6 steps) the transducer took **about 145 ms where the chain took 235 ms**, and it made **about half the garbage**. That is a
gain of 1.5 to 2 times. It is real and useful when the work runs constantly, but it is not magic.

### Story 2: you must not do extra work

`map` calls a slow function (a request over the network, a heavy calculation), and you need only the **first**
result. A chain over a vector or a range calls the function **32 times** before `take` can stop it, because lazy
sequences work in chunks of 32. A transducer calls it **once**. If each call takes a second, that is 32 seconds
against 1. Here the chain is actually **worse**, not just slower.

### Story 3: you write the steps once and use them in several places

"Trim, drop the blanks, lower-case" is needed on a vector in the tests, on the lines of a file in production, and
on a **core.async channel** in the network code. A transducer is **one definition** used in all three places, and
you choose the result each time (a vector, a set, a count). With chains you write the steps again for each place. A
channel can take a transducer directly, but it cannot take a `->>` chain at all. This reason has **nothing to do
with speed or size**.

### So which one do you need?

If none of the three stories is yours, use `->>`. When one is, you will know it, and then this lesson tells you what to
do. The rest of the section gives the details of the stories.

## The details behind the stories

### What a chain really does

In `(->> orders (filter :paid?) (map :total) (reduce +))` every step makes a **new lazy sequence** for the next step
to read. With three steps there are three sequences, and for every item each of them creates small objects that are
thrown away a moment later.

Picture a kitchen with three stations: wash, peel, slice. In a **chain**, every station puts its results into a
**new crate** and passes the crate on. In the end the crates are thrown away. With a **transducer**, the stations
stand in a row, and each vegetable is **handed on** from one station to the next. There is one conveyor belt and
**no crates**. The work is the same. The crates are the difference.

### Story 1 in numbers: less garbage, so it is faster

The crates cost time and memory, and the bill grows with the number of items **and** the number of steps. Here are
measurements for 10 million numbers: keep the odd ones, add 1, double, and sum. The transducer is
`(transduce (comp (filter odd?) (map inc) (map double-it)) + coll)`, and the chain is the same steps with `->>`.
The times are medians of 5 runs on one computer, after warming up, with the normal JVM settings. **Yours will
differ**, but the ratios are about the same:

| The job | Chain with `->>` | Transducer |
|---|---|---|
| 3 steps, source `(range N)`, sum | 140 ms | 70 ms |
| 3 steps, source a vector, sum | 125 ms | 80 ms |
| 6 steps, source a vector, sum | 235 ms | 145 ms |
| 3 steps, result collected into a vector | 180 ms | 120 ms |
| garbage collections during 5 runs | 4 to 8 | 2 to 5 |

So the transducer is **about 1.5 to 2 times faster** and makes **about half the garbage**, and the gain grows
when you add steps. It is not a miracle: it is not 100 times faster. You can measure it yourself. Run each line
several times, because the first runs are slower while the JVM warms up:

```clojure
(def big (vec (range 5000000)))
(time (->> big (filter odd?) (map inc) (reduce +)))
(time (transduce (comp (filter odd?) (map inc)) + big))
```

**On small data the difference does not exist in practice.** For a 100-item vector, a chain took about 1.6
*millionths* of a second and the transducer about 1.2. Both are instant. Use the clearer one.

### Story 2 in code: exactly the work you asked for

Lazy sequences made from a vector or a range are read in **chunks of 32**, so a chain may do more work than you
need. A transducer does exactly one item at a time, and it stops the moment it has enough:

```clojure
(def touched (atom 0))
(defn touch! [x] (swap! touched inc) x)
(reset! touched 0)
(doall (take 1 (map touch! (range 100))))             ; => (0)
@touched                                              ; => 32
(reset! touched 0)
(into [] (comp (map touch!) (take 1)) (range 100))    ; => [0]
@touched                                              ; => 1
```

One item was wanted. The chain called `touch!` 32 times, and the transducer once. If the function in `map` is slow,
a chain over a chunked source wastes up to 31 calls before `take` can stop it. (Effects belong in `doseq` or
`run!`, not in `map`, but a **slow pure function** has the same problem.)

### Story 3 in short: the steps are a value

The chain names its source, and it ends in a `reduce`. The steps of a transducer are **a value with no source and no
end**. You write them once, give them a name, and use them on a vector today, on lines read from a file tomorrow, on
a channel next week, and you choose the result each time. The rest of this lesson shows how.

## The idea: a collection function without the collection

Call `map` with only **one** argument, the function, and you get back not a sequence, but a **step**: "do this to
every item that comes through". That step is a **transducer**. The same is true of `filter`, `take` and many more:

```clojure
(map inc)          ; a step: add 1 to each item
(filter even?)     ; a step: keep the even items
(take 3)           ; a step: let three items through, then stop
```

A step is a recipe for **one item at a time**. It knows nothing about where items come from or where they go. To
use it you need a **runner**. The runner supplies the items and collects the results. The simplest runner is `into`:

```clojure
(into [] (map inc) [1 2 3])             ; => [2 3 4]
(into [] (filter even?) [1 2 3 4])      ; => [2 4]
(into #{} (map inc) [1 2 3])            ; => #{2 3 4}
```

Read `(into [] (map inc) [1 2 3])` as: "**into** a vector, **with the step** add-one, **from** this vector". The
step sits in the middle, between where the results go and where the items come from.

## Several steps: comp

Join steps with `comp`. The items go through them **from left to right**:

```clojure
(def xf (comp (filter :paid?) (map :total)))
(into [] xf orders)                      ; => [12 8]
```

Here is the part that confuses people. With normal functions, `(comp f g)` runs `g` first and `f` last. With
transducers it is the other way round: `(comp (filter :paid?) (map :total))` runs `filter` first, exactly in the
order you would write in `->>`. So **read a `comp` of transducers from left to right**. The order matters:

```clojure
(into [] (comp (map inc) (filter even?)) [1 2 3 4])   ; => [2 4]
(into [] (comp (filter even?) (map inc)) [1 2 3 4])   ; => [3 5]
```

In the first, the numbers become `2 3 4 5` and then the even ones are kept. In the second, the even ones (`2 4`) are
kept first and then made bigger.

## The runners: into, transduce, sequence

There are three runners you will use. They differ in **what comes out**. The step (`xf`) always comes **before** the
source of the items.

| Runner | Shape | What you get |
|---|---|---|
| `into` | `(into to xf from)` | a collection of the same kind as `to` |
| `transduce` | `(transduce xf f coll)` or `(transduce xf f init coll)` | whatever the function `f` builds, often one number |
| `sequence` | `(sequence xf coll)` | a lazy sequence |

```clojure
(transduce (map :total) + orders)                 ; => 25
(transduce (map :total) + 100 orders)             ; => 125
(sequence (map inc) [1 2 3])                      ; => (2 3 4)
```

`transduce` is `reduce` with a step in front: `(transduce xf f init coll)` is like `(reduce f init coll)`, with
every item first passed through `xf`. Without `init` it starts from `(f)`, the call of `f` with no arguments.
`(+)` is `0` and `(conj)` is `[]`, so `+` and `conj` work. `(max)` is an error, so give `max` an `init`:

```clojure
(transduce (map inc) conj [1 2 3])                ; => [2 3 4]
(transduce (filter odd?) max 0 [1 5 3])           ; => 5
```

### Maps too: into {}

`into {}` accepts `[key value]` pairs, so a step that produces pairs turns a collection into a map. And a map gives
its entries as pairs, so you can filter and change a map and get a map back, which is what `into {}` is for:

```clojure
(into {} (map (fn [x] [x (* x x)])) [1 2 3])      ; => {1 1, 2 4, 3 9}
(into {} (filter (fn [[k v]] (pos? v))) {:a 1 :b 0})  ; => {:a 1}
```

## The steps you can use

Most of the sequence functions you know have a one-argument form that is a step:

| Step | What it does |
|---|---|
| `(map f)`, `(map-indexed f)` | change each item; `f` also gets the position |
| `(filter pred)`, `(remove pred)` | keep, or drop, the items that pass |
| `(keep f)`, `(keep-indexed f)` | change each item and drop the `nil` results |
| `(take n)`, `(take-while pred)`, `(take-nth n)` | let some items through, stop early |
| `(drop n)`, `(drop-while pred)` | skip items at the start |
| `(distinct)`, `(dedupe)` | drop repeats, or only repeats that follow each other |
| `(mapcat f)`, `cat` | each item gives a collection, and the items of all of them come out |
| `(partition-all n)`, `(partition-by f)` | group the items: in batches of `n`, or whenever `(f item)` changes |
| `(interpose sep)` | put `sep` between items |
| `(replace smap)` | swap items using a map |
| `(halt-when pred)` | stop the whole run when an item passes `pred` |

A few examples, one for each kind:

```clojure
(into [] (map-indexed vector) [:a :b])            ; => [[0 :a] [1 :b]]
(into [] (keep {:a 1 :b 2}) [:a :x :b])           ; => [1 2]
(into [] (drop 2) [1 2 3 4])                      ; => [3 4]
(into [] (dedupe) [1 1 2 2 1])                    ; => [1 2 1]
(into [] (distinct) [1 1 2 2 1])                  ; => [1 2]
(into [] cat [[1 2] [3]])                         ; => [1 2 3]
(into [] (mapcat :items) orders)
; => [:tea :jam :tea :bread :tea]
(into [] (partition-all 2) [1 2 3 4 5])           ; => [[1 2] [3 4] [5]]
(into [] (partition-by even?) [2 4 1 3 6])        ; => [[2 4] [1 3] [6]]
(transduce (interpose ", ") str ["a" "b" "c"])    ; => "a, b, c"
(into [] (replace {:a 1}) [:a :b])                ; => [1 :b]
```

`cat` has no brackets: it is already a step, not a function that makes one. `(mapcat f)` is `(comp (map f) cat)`.

**Not everything is a step.** A step sees one item at a time and cannot look at the whole collection. So `sort`,
`reverse`, `group-by`, `frequencies`, `last` and `count` have no step form. Collect first, then call them:
`(sort (into [] xf coll))`. `partition` without `-all` is also missing: use `partition-all`.

## How it runs: one item at a time

When you write `(->> [1 2] (map f) (map g))`, the first `map` handles **all** the items, and then the second one
does. With a transducer, **one item goes through every step, and then the next item starts**. The next example
records the order in which the steps see the items:

```clojure
(def seen (atom []))
(defn spy [tag] (map (fn [x] (swap! seen conj [tag x]) x)))
(into [] (comp (spy :a) (spy :b)) [1 2])
@seen                  ; => [[:a 1] [:b 1] [:a 2] [:b 2]]
```

Because of this, no step ever builds a sequence for the next one: this is where the name "without intermediate
collections" comes from. (The section "Why transducers?" at the top has the measurements.)

## Stopping early

A step such as `take` can tell the runner: "enough, stop reading". This works with **endless** sources, and with
big ones where you want only the first few matches:

```clojure
(into [] (take 3) (range))                           ; => [0 1 2]
(into [] (comp (filter even?) (take 3)) (range))     ; => [0 2 4]
(into [] (comp (map inc) (take-while #(< % 5))) (range))   ; => [1 2 3 4]
(transduce (halt-when neg?) conj [1 2 -3 4])         ; => -3
```

`halt-when` ends the run and gives back the item that made `pred` true, instead of the collected results. Use it
as a search: "stop at the first bad item, and show it to me".

## Patterns

### One recipe, many sinks

Write the steps once, give them a name, and use them with any runner. The recipe is cleaning up names:

```clojure
(def clean (comp (map str/trim) (remove str/blank?) (map str/lower-case)))
(def names ["  Ann " "" "BO" "   " "ann"])
(into [] clean names)                           ; => ["ann" "bo" "ann"]
(into #{} clean names)                          ; => #{"ann" "bo"}
(transduce clean (completing (fn [n _] (inc n))) 0 names)   ; => 3
```

The last line counts the items that come out. `completing` turns a two-argument function into a full reducing
function (see below).

### Read a file line by line

`line-seq` gives the lines of a reader. Do all the work **inside** `with-open`, because the lines are read from the
file as you use them, and the file is closed when `with-open` ends:

```clojure
(with-open [r (java.io.BufferedReader. (java.io.StringReader. "a\nb\nc"))]
  (into [] (map str/upper-case) (line-seq r)))
; => ["A" "B" "C"]
```

With `take` in the steps, only the lines you need are read. A file of a million lines costs nothing if you want the
first three matches.

### Batches

`partition-all` cuts the stream into groups of at most `n`. It is the tool for "send 100 rows at a time to the
database" or "show 10 results per page":

```clojure
(into [] (partition-all 3) (range 7))
; => [[0 1 2] [3 4 5] [6]]
```

### Flatten one level

When every item holds a collection, `mapcat` (or `cat`) joins them. It is how you go from orders to the list of
all the items ever ordered: `(into [] (mapcat :items) orders)`, shown above.

### Clean first, then summarize

```clojure
(transduce (comp (filter :paid?) (map :total)) + orders)          ; => 20
(transduce (comp (mapcat :items) (distinct)) conj orders)
; => [:tea :jam :bread]
```

### Counting and grouping with your own reducing function

`transduce` takes any function with two arguments: the result so far, and the next item. It has to return the new
result. If it has only these two arities, wrap it in `completing`:

```clojure
(def count-by-item
  (completing (fn [m item] (update m item (fnil inc 0)))))
(transduce (mapcat :items) count-by-item {} orders)
; => {:tea 3, :jam 1, :bread 1}
```

There is no step for `group-by` or `frequencies`. This is how you do the same job in a transducer pipeline: the
reducing function holds the map that you are building, exactly like the `reduce` in the maps lesson.

### Map in, map out

```clojure
(def stock {:screws 120 :nails 0 :glue 4})
(into {}
      (comp (filter (fn [[_ n]] (pos? n)))
            (map (fn [[k n]] [(name k) n])))
      stock)
; => {"screws" 120, "glue" 4}
```

## Writing your own step

You rarely need to, but then a transducer stops being magic. A step is a function that takes a **reducing
function** `rf` (the next thing in line) and returns a new reducing function. That function has three arities:
nothing (start), the result (finish), and the result with an item (one step). Here is `map`:

```clojure
(defn my-map [f]
  (fn [rf]
    (fn
      ([] (rf))
      ([result] (rf result))
      ([result x] (rf result (f x))))))
(into [] (my-map inc) [1 2 3])                      ; => [2 3 4]
```

Only the last arity does the work. It calls `rf` to hand on the changed item. **If it does not call `rf`, the item
is dropped**: that is how `filter` works. To stop the whole run, return `(reduced result)`.

A step that needs a **memory** (a counter, the last item) keeps it in a `volatile!`, created **inside** `(fn [rf] ...)`
so that every run starts fresh:

```clojure
(defn running-sum []
  (fn [rf]
    (let [total (volatile! 0)]
      (fn
        ([] (rf))
        ([result] (rf result))
        ([result x] (rf result (vswap! total + x)))))))
(into [] (running-sum) [1 2 3 4])                   ; => [1 3 6 10]
```

`take`, `dedupe` and `partition-all` are built the same way.

## Common traps

- **`comp` reads left to right here**, unlike `comp` of normal functions.
- **Do not add the collection**: `(into [] (map inc [1 2 3]))` is a sequence `(map inc [1 2 3])` poured into a
  vector. It works, but it is not a transducer, and it builds the intermediate sequence.
- **`transduce` without `init` calls `(f)`.** `max`, `min` and `-` have no zero-argument form, so give them an
  `init`.
- **A function with two arities is not enough for `transduce`.** It also needs the one-argument "finish" call.
  That is what `completing` adds.
- **Laziness and `with-open`.** `sequence` is lazy. If the source is a reader, collect the result with `into`
  **inside** `with-open`, or you read from a closed file.
- **Side effects.** Keep the steps pure. A `println` in a `map` inside a `sequence` happens when the item is read,
  and maybe never.
- **Do not use them everywhere.** For one step on a small collection, `(map inc xs)` is simpler, and simple code
  wins.

## When do I use one?

| Situation | Use |
|---|---|
| I do the same steps in several places, or to several kinds of result | a named `comp` of steps, used with `into`, `transduce`, ... |
| The source is big, endless, or a reader, and I want only the first items | steps with `take`, run with `into` |
| I want a number or a map out of a pipeline, not a sequence | `transduce` with a reducing function |
| I group or batch a stream | `partition-all`, `partition-by` |
| The data arrives on a core.async channel | the same steps in `(chan size xf)` |
| It is one `map` or `filter` on a short list | a plain sequence function |

## Summary

- `(map f)`, `(filter p)`, `(take n)` with **no collection** are **steps**. A step works on one item at a time and
  does not know its source or its result.
- `comp` joins steps; the items flow **left to right**.
- Run a pipeline with `(into to xf from)`, `(transduce xf f init coll)` or `(sequence xf coll)`.
  The step always comes before the source.
- The same steps work on vectors, lines of a file, endless sequences and channels, and can end in a vector, a set,
  a map, a number or a string.
- `take`, `take-while` and `halt-when` stop the run early.
- For your own reducing function use `completing`; for your own step, wrap `rf` with three arities.
