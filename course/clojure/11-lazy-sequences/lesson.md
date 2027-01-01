---
id: clojure/lazy-sequences
title: Lazy Sequences
source: original
requires: [clojure/sequences]
---
So far the sequences in this course were built from collections that already existed. They do not have to be.
A sequence is only an *interface*: it must be able to answer "what is the first item?" and "what is the rest?",
and nothing says those answers must be stored somewhere. They can be worked out **only when someone asks**. Such a
sequence is **lazy**, and laziness lets you describe things that would be impossible to build in advance, such as
"all the whole numbers".

> **In this course:** the value that **Run** displays is printed with at most 100 items of any collection, so you
> can safely look at an infinite sequence. (In a plain REPL, you would set `*print-length*` to get the same
> protection, since printing a sequence with no end never finishes.)

## Sequences without an end

Some functions produce sequences that never finish. `repeat` repeats one value for ever, and `cycle` repeats a
whole collection:

```clojure
(take 3 (repeat "tick"))        ; => ("tick" "tick" "tick")
(take 7 (cycle [1 2 3]))        ; => (1 2 3 1 2 3 1)
```

`iterate` builds each item by applying a function to the previous one, starting from a value you give it:

```clojure
(take 5 (iterate inc 1))        ; => (1 2 3 4 5)
(take 6 (iterate #(* 2 %) 1))   ; => (1 2 4 8 16 32)
(nth (iterate #(* 2 %) 1) 10)   ; => 1024
```

Nothing is stored for the whole sequence, and nothing is computed beyond the point you ask about. That is why asking
for `(nth ... 10)` of a never-ending sequence is fine. The tool for cutting infinity down to size is `take` (and
`take-while`, which stops at the first failing item). Note that what you get from `iterate` is not a thing that
*changes*. It is an ordinary immutable sequence whose items happen to be generated on demand.

## Laziness is everywhere

Many of the sequence functions you already know are lazy, which means you can stack them on an infinite
sequence and still get an answer:

```clojure
(take 5 (map #(* % %) (iterate inc 1)))            ; => (1 4 9 16 25)
(take 3 (filter even? (iterate inc 1)))            ; => (2 4 6)
(take 4 (interleave (iterate inc 1) (cycle [:a :b])))   ; => (1 :a 2 :b)
```

Such an expression is less like a list and more like an **assembly line** that is switched on only when you start
taking things off the end. This is the "pay only for what you use" property: describe the whole computation
cheaply, and do the work for just the part you read.

A practical example: generating plenty of test data without typing it. Cycle two short lists against a counter and
you have unlimited distinct records:

```clojure
(def names (cycle ["Ana" "Bo" "Cy"]))
(def ids (iterate inc 1))
(take 4 (map (fn [id n] {:id id :name n}) ids names))
;; => ({:id 1, :name "Ana"} {:id 2, :name "Bo"} {:id 3, :name "Cy"} {:id 4, :name "Ana"})
```

## Building your own

The tool for making a lazy sequence from scratch is `lazy-seq`. It wraps an expression and delays evaluating it
until someone asks for the sequence's contents. A sequence that counts up from `n`:

```clojure
(defn counting-from [n]
  (cons n (lazy-seq (counting-from (inc n)))))

(take 3 (counting-from 10))      ; => (10 11 12)
```

The recursive call is *inside* `lazy-seq`, so it does not run until the rest of the sequence is needed. That is what
keeps this from recursing for ever. To make a lazy sequence that **ends**, return `nil` (or an empty result) when
you run out of input:

```clojure
(defn my-map [f coll]
  (when (seq coll)
    (cons (f (first coll))
          (lazy-seq (my-map f (rest coll))))))
```

Because it only works one step at a time, this even works on an infinite input.

## Surprises to watch for

**Nothing happens until the sequence is read.** This is the main trap with side effects. This line prints nothing:

```clojure
(map println ["a" "b" "c"])       ; creates a lazy sequence; nothing has run yet
```

(In a real REPL the printed result would force it, which makes it look as though it worked. In a program it would
silently do nothing.) When you want the effects *now*, use `doseq`, which is eager and made for side effects, or
force a lazy sequence with `doall`:

```clojure
(doseq [x ["a" "b" "c"]] (println x))      ; prints all three, returns nil
(doall (map println ["a" "b" "c"]))        ; forces the lazy sequence to run
```

**Timing can mislead.** Lazy sequences are often realised in chunks, so a few items more than you asked for may be
computed. Don't depend on exactly when something runs; keep the functions you map over pure.

**Some functions are not lazy.** `count`, `sort`, `reduce` and `last` must see every item, so on an infinite
sequence they never return. Always `take` first.

**`repeatedly`** is the function version of `repeat`: it calls a function again and again and gives a lazy sequence
of the results. It suits calls whose result changes, such as reading the next message or a random number:

```clojure
(take 3 (repeatedly #(rand-int 10)))     ; three random digits
```

## Delaying a single value

A lazy sequence postpones work item by item. `delay` does the same for a single value. The body runs the first time someone
asks for the value with `@` (or `force`), and the result is kept for every later request:

```clojure
(def answer (delay (println "computing...") 42))
(realized? answer)    ; => false
@answer               ; => 42 (and prints computing... the first time only)
@answer               ; => 42
(realized? answer)    ; => true
```

A delay is a good home for something that is expensive to set up and might not be needed at all, such as a connection or a
large configuration file.

## Holding on to the head

A lazy sequence only uses memory for the items that are still referenced. If you walk through a huge sequence once,
the items you have passed can be thrown away as you go. But if something still holds the **start** of the sequence, every item
realized since then has to be kept. With `(let [nums (range 100000000)] (println (count nums)) (first nums))`, the `first`
at the end keeps `nums` alive while `count` walks the whole sequence, so all hundred million numbers end up in memory at
once. Without the `first`, the same `count` runs in constant memory. When a program runs out of memory on a sequence it only
reads once, look for a name that still refers to the head.

## Summary

*The next lesson, [Lazy Sequences: Patterns and Traps](/lesson/clojure/lazy-in-practice), covers chunking, forcing, use-case patterns and the traps in more depth.*

- A lazy sequence computes its items when they are asked for. Infinite ones (`repeat`, `cycle`, `iterate`,
  `range` with no end) are fine as long as you `take` a finite part.
- `map`, `filter` and friends are lazy, so pipelines on infinite sources work.
- `lazy-seq` builds your own; put the recursive call inside it.
- Laziness plus side effects is a trap: use `doseq` or `doall` when you need the effects to happen.
