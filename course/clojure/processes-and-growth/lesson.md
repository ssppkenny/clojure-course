---
id: clojure/processes-and-growth
title: Processes and How They Grow
source: original
requires: [clojure/recursion]
---
Two functions can give the same answer and still differ enormously in the work they do. One finishes at once, the other
would run longer than you can wait. This lesson looks at the **shape of the work** a function creates, and at three ways
to keep it small. The ideas in this lesson come from [Structure and Interpretation of Computer Programs](https://mitpress.mit.edu/9780262510875/structure-and-interpretation-of-computer-programs/) by Abelson and Sussman, a book written in Scheme. The examples and exercises here are original, written for Clojure.

## Deferred work, and work done as you go

Here are two ways to compute a factorial. The first multiplies **after** the recursive call returns:

```clojure
(defn fact [n]
  (if (zero? n)
    1
    (*' n (fact (dec n)))))
```

To compute `(fact 4)` it must remember four multiplications that wait:

```text
(fact 4) = (* 4 (fact 3))
         = (* 4 (* 3 (fact 2)))
         = (* 4 (* 3 (* 2 (fact 1))))
         = (* 4 (* 3 (* 2 1)))
         = 24
```

The pile of waiting multiplications grows with `n`: a very large `n` runs out of stack. The second version does the
multiplication **as it goes**, carrying the result so far:

```clojure
(defn fact-loop [n]
  (loop [i n, acc 1]
    (if (zero? i)
      acc
      (recur (dec i) (*' acc i)))))

(fact 20)         ; => 2432902008176640000
(fact-loop 20)    ; => 2432902008176640000
```

Nothing waits, so the state is only `i` and `acc`, however large `n` is. Scheme turns a call in the last position into a
loop on its own. The JVM does not, which is why Clojure asks you to say `recur`. The idea is the same: when nothing is
left to do after the call, nothing needs remembering.

## Two calls in one: a tree

Some definitions call themselves **twice**. The Fibonacci numbers are the classic case: each one is the sum of the
two before it.

```clojure
(def calls (atom 0))

(defn fib [n]
  (swap! calls inc)
  (if (< n 2)
    n
    (+ (fib (- n 1)) (fib (- n 2)))))

(fib 10)     ; => 55
@calls       ; => 177
(reset! calls 0)
(fib 20)     ; => 6765
@calls       ; => 21891
```

Going from `(fib 10)` to `(fib 20)` made the answer 123 times larger, and the number of calls 124 times larger: the work grows as fast as the answer. Every call makes two more,
and most of them repeat work done elsewhere in the tree: `(fib 18)` is computed inside `(fib 19)` and again inside
`(fib 20)`. For `(fib 80)` the calls would take years.

## Remember what you have computed

The first cure is to remember each answer. `memoize` wraps a function and keeps its results:

```clojure
(def fast-fib
  (memoize (fn [n]
             (if (< n 2)
               n
               (+ (fast-fib (- n 1)) (fast-fib (- n 2)))))))

(fast-fib 80)    ; => 23416728348467685
```

Notice that the function calls `fast-fib`, the memoized one, and not itself directly. Each number is computed once, and the
tree collapses into a line.

The second cure is to turn the tree into a loop. To go from one Fibonacci number to the next you only need the last two:

```clojure
(defn fib-loop [n]
  (loop [a 0, b 1, i n]
    (if (zero? i)
      a
      (recur b (+ a b) (dec i)))))

(fib-loop 80)    ; => 23416728348467685
```

## Counting ways to change money

A question that is natural as a tree: in how many ways can you make an amount from a list of coins? Choose the first coin.
Either **never use it** again (count the ways with the other coins), or **use it once** (count the ways for the amount
that is left, with all the coins).

```clojure
(defn count-change [amount coins]
  (cond
    (zero? amount) 1
    (or (neg? amount) (empty? coins)) 0
    :else (+ (count-change amount (rest coins))
             (count-change (- amount (first coins)) coins))))

(count-change 100 [50 25 10 5 1])    ; => 292
```

The three `cond` cases are the base cases of the tree: an exact match is one way, running out of money or coins is none.

## Fewer steps for a big input

How many steps does a function need if you double its input? That is its **growth**.

| Function | Steps for input `n` | Doubling `n` |
|---|---|---|
| `fact-loop`, summing a list | about `n` | doubles the work |
| `fib` as a tree | about 1.6 to the power `n` | squares the work |
| `fast-fib`, `fib-loop` | about `n` | doubles the work |
| the `power` below, `my-gcd` | about log `n` | adds one step |

The best case is to **halve** the problem at every step. To compute `b` to the power `n`, square the result for `n/2`:

```clojure
(defn power [b n]
  (cond
    (zero? n) 1
    (even? n) (let [half (power b (quot n 2))] (*' half half))
    :else     (*' b (power b (dec n)))))

(power 2 100)    ; => 1267650600228229401496703205376N
```

A million would need about 20 multiplications instead of a million. Euclid's method for the **greatest common divisor** shrinks
quickly in the same way. It uses the fact that `gcd(a, b)` equals `gcd(b, a mod b)`:

```clojure
(defn my-gcd [a b]
  (if (zero? b)
    a
    (recur b (mod a b))))

(my-gcd 206 40)    ; => 2
```

## Summary

A recursive call that must wait for its result leaves work pending. A call in the last position, with `recur`, leaves
none. A function that calls itself twice makes a tree, which `memoize` or a loop can turn into a line. And halving the
problem each step, as `power` and `my-gcd` do, turns an unusable cost into a tiny one.
