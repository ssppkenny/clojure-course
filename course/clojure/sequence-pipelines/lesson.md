---
id: clojure/sequence-pipelines
title: Sequences as Pipelines: Searching with for
source: original
requires: [clojure/sequences, clojure/recursion]
---
Many programs are a **pipeline**: generate the items, keep the ones you want, transform them, and combine the result.
Written that way they are short and easy to check. This lesson uses the idea for harder problems: pairs, permutations, subsets
and a chess puzzle, with `for` as the search tool. The ideas in this lesson come from [Structure and Interpretation of Computer Programs](https://mitpress.mit.edu/9780262510875/structure-and-interpretation-of-computer-programs/) by Abelson and Sussman, a book written in Scheme. The examples and exercises here are original, written for Clojure.

## Generate, keep, transform, combine

The sum of the squares of the odd numbers up to 10:

```clojure
(->> (range 1 11)
     (filter odd?)
     (map #(* % %))
     (reduce +))    ; => 165
```

Every step takes a sequence and gives a sequence, except the last, which combines. The same shape works when the items
come from a nested structure. `flatten` turns the nested vectors into one flat sequence of leaves:

```clojure
(->> [[1 2] [3 [4 5]]]
     flatten
     (filter odd?)
     (map #(* % %))
     (reduce +))    ; => 35
```

## Pairs: nested loops in one expression

`for` takes one or more `name collection` pairs, and goes through **every combination**, the last name changing fastest.
`:when` keeps only some of them.

```clojure
(for [i [1 2 3], j [:a :b]] [i j])
; => ([1 :a] [1 :b] [2 :a] [2 :b] [3 :a] [3 :b])

(for [i (range 1 5), j (range 1 i)] [i j])
; => ([2 1] [3 1] [3 2] [4 1] [4 2] [4 3])
```

The second `for` uses `i` inside its own collection: for each `i`, `j` runs from 1 up to just below `i`. With `:when`,
the pairs `[i j]` with `i + j` even:

```clojure
(for [i (range 1 5), j (range 1 i) :when (even? (+ i j))] [i j])
; => ([3 1] [4 2])
```

`mapcat` does the same work with functions: it maps and joins the results. `for` is usually easier to read.

## Searching by trying everything

A search problem becomes a `for` with conditions. Whole numbers `a`, `b`, `c` up to 20 with `a² + b² = c²`:

```clojure
(for [a (range 1 21)
      b (range a 21)
      c (range b 21)
      :when (= (+ (* a a) (* b b)) (* c c))]
  [a b c])
; => ([3 4 5] [5 12 13] [6 8 10] [8 15 17] [9 12 15] [12 16 20])
```

This tries 1540 combinations and shows the ones that fit. It is slow for big problems, but you can often make it faster
by putting a `:when` right after the name it tests, so that bad choices are dropped early, before the later names are tried.

## All the arrangements

The **permutations** of a collection are all the orders it can be in. Think recursively. Choose one item `x` to go first.
After it come the permutations of what is left:

```clojure
(defn permutations [items]
  (if (empty? items)
    [[]]
    (for [x items
          rest-perm (permutations (remove #{x} items))]
      (cons x rest-perm))))

(permutations [1 2 3])
; => ((1 2 3) (1 3 2) (2 1 3) (2 3 1) (3 1 2) (3 2 1))
```

The empty collection has exactly one permutation: the empty one, `[[]]`. That is the base case that makes it work. (The
version here assumes the items are all different, since `remove #{x}` removes every copy of `x`.)

The **subsets** of a collection come from a similar idea. Take the subsets of everything but the first item. Each of them can
appear with the first item or without:

```clojure
(defn subsets [items]
  (if (empty? items)
    [[]]
    (let [others (subsets (rest items))]
      (concat others (map #(cons (first items) %) others)))))

(subsets [1 2 3])
; => ([] (3) (2) (2 3) (1) (1 3) (1 2) (1 2 3))
```

## Building a solution one step at a time

Place eight queens on a chessboard so that none attacks another. The trick: place them **column by column**, and keep all
the partial solutions that are still safe. Each solution is a vector with the row of the queen in each column so far.
Add one more column to every solution by trying every row, and keep the safe ones:

```clojure
(defn safe? [placed row]
  (let [col (count placed)]
    (every? (fn [[c r]]
              (and (not= r row)
                   (not= (abs (- r row)) (- col c))))
            (map-indexed vector placed))))

(defn queens [n]
  (reduce (fn [solutions _]
            (for [placed solutions
                  row (range n)
                  :when (safe? placed row)]
              (conj placed row)))
          [[]]
          (range n)))

(count (queens 8))      ; => 92
(first (queens 6))      ; => [1 3 5 0 2 4]
```

`(map-indexed vector placed)` pairs each earlier column with its row. A new queen is unsafe in the same row, or on a diagonal:
the difference of rows then equals the difference of columns. The `reduce` runs once per column, and its value is
"all safe placements so far". There are 92 solutions, found with about 16 thousand safety checks instead of looking at all
16 million ways to put one queen in each of 8 columns.

## Summary

Write a problem as generate, keep, transform, combine. `for` with several names tries every combination, and `:when` keeps
the good ones. Recursion on the *rest* gives permutations and subsets. Building solutions column by column, dropping the
bad partial ones early, is how you search big spaces.
