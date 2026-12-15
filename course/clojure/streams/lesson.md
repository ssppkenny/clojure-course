---
id: clojure/streams
title: Streams as Lazy Sequences
source: original
requires: [clojure/lazy-sequences]
---
A **stream** is a sequence whose items are made only when someone asks for them. That lets you write a sequence that never
ends, or one that is defined in terms of itself. Clojure's lazy sequences already work this way, so this lesson shows how
to use them for the classic stream examples, and where they behave differently from the textbook ones. The ideas in this lesson come from [Structure and Interpretation of Computer Programs](https://mitpress.mit.edu/9780262510875/structure-and-interpretation-of-computer-programs/) by Abelson and Sussman, a book written in Scheme. The examples and exercises here are original, written for Clojure.

## A tail that is made later

A lazy sequence is a first item plus a promise of the rest. `lazy-seq` makes the promise, and `cons` puts an item in front:

```clojure
(defn integers-from [n]
  (cons n (lazy-seq (integers-from (inc n)))))

(take 5 (integers-from 1))    ; => (1 2 3 4 5)
```

Without the `lazy-seq`, `integers-from` would call itself without end. With it, the next call is made only when
something asks for the next item. The results are **kept**: asking again does not run the code again.

## A sequence defined in terms of itself

The Fibonacci numbers start with 0 and 1, and each later number is the sum of the two before it. Add the sequence to its
own tail, shifted by one, and you get the sequence:

```clojure
(def fibs
  (lazy-cat [0 1] (map + fibs (rest fibs))))

(take 10 fibs)    ; => (0 1 1 2 3 5 8 13 21 34)
```

`lazy-cat` is `concat` that does not look at its arguments until needed, so `fibs` may mention itself. Read the second
part as "pair every item with the next one and add them". This works because `map` can take two sequences, and stops
at the shorter.

## The sieve

A prime number has no divisors but 1 and itself. The sieve of Eratosthenes takes the numbers from 2, keeps the first one,
and strikes out its multiples from the rest. Then it does the same with what remains:

```clojure
(defn sieve [s]
  (lazy-seq
    (let [p (first s)]
      (cons p (sieve (remove #(zero? (rem % p)) (rest s)))))))

(def primes (sieve (iterate inc 2)))

(take 10 primes)    ; => (2 3 5 7 11 13 17 19 23 29)
```

Every prime adds one more `remove` to the pipeline. Nothing is computed beyond what you take.

## Sums, and a sequence that converges slowly

`reductions` is like `reduce`, but it gives **every** running total:

```clojure
(take 6 (reductions + (iterate inc 1)))    ; => (1 3 6 10 15 21)
```

The number pi satisfies `pi/4 = 1 - 1/3 + 1/5 - 1/7 + ...`. The terms alternate in sign, and the denominators are the odd
numbers. The running totals, multiplied by 4, approach pi:

```clojure
(def pi-stream
  (reductions + (map / (cycle [4.0 -4.0]) (iterate #(+ % 2) 1))))

(take 4 pi-stream)    ; => (4.0 2.666666666666667 3.466666666666667 2.8952380952380956)
```

The values go above and below pi, and slowly: you need about a thousand terms for three correct digits.

## Speeding up a sequence

Averaging two neighbours of such a see-saw sequence helps, and Euler found a better way. For three neighbours `s0`, `s1`,
`s2` of a sequence, the transformed value is `s2 - (s2 - s1)² / (s0 - 2·s1 + s2)`. As a function on whole
sequences:

```clojure
(defn euler-transform [s]
  (map (fn [[s0 s1 s2]]
         (- s2 (/ (* (- s2 s1) (- s2 s1))
                  (+ s0 (* -2 s1) s2))))
       (partition 3 1 s)))

(take 4 (euler-transform pi-stream))
; => (3.166666666666667 3.1333333333333337 3.1452380952380956 3.13968253968254)
```

After just four terms we are within 0.002 of 3.14159. The result is again a sequence, so it can be transformed again, and
again:

```clojure
(take 4 (map first (iterate euler-transform pi-stream)))
; => (4.0 3.166666666666667 3.142105263157895 3.141599357319005)
```

`(iterate euler-transform pi-stream)` is an endless sequence of sequences: the original, its transformation, the
transformation of that, and so on. Taking the first item of each gives numbers that get better quickly: the fourth is
within 0.00001 of pi.

## Where Clojure differs from the textbook

1. **Chunking.** A stream in the textbook never computes more than you ask for. Many Clojure sequences compute a block of
   **32** items at once. `(first (map f (range 100)))` calls `f` 32 times, because `range` makes its items in chunks.
   `(iterate inc 0)` is not chunked. This is harmless for pure functions, and surprising when `f` prints or is slow.
   The cure is to build the sequence one item at a time:

   ```clojure
   (defn unchunk [s]
     (lazy-seq
       (when-let [s (seq s)]
         (cons (first s) (unchunk (rest s))))))
   ```

2. **Self-reference needs a name.** `fibs` works as a `def`, because the var exists before its value is made. The same
   definition inside `let`, `(let [xs (lazy-cat [1] (map inc xs))] ...)`, fails: `xs` isn't visible in its own definition.
3. **No special names.** The textbook has `stream-car` and `stream-cdr`. In Clojure these are `first` and `rest`, and the
   stream operations are the sequence functions you already know.
4. **Holding the head.** A sequence that you keep a name for is kept completely in memory as far as it was produced.
   A `(def primes ...)` that you have read to the millionth prime holds a million primes.

## Summary

`(cons x (lazy-seq ...))` is the building block, `lazy-cat` allows a sequence to mention itself, and `iterate`,
`reductions`, `map` over several sequences and `partition` combine them. Keep in mind that many sequences are chunked,
and that a named lazy sequence is remembered.
