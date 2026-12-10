---
id: clojure/recursion
title: Recursion
source: original
requires: [clojure/more-capable-functions, clojure/collections]
---
Clojure has no `for` loop with a counter and no `while` that changes a variable. When `map`, `filter` and `reduce` don't fit,
the tool left is **recursion**: a function that solves a problem by solving a smaller version of the same problem. This
lesson covers plain recursion and its limits, `loop` and `recur`, the rule about tail position, recursion over nested data,
functions that call each other with `trampoline`, and a search through a graph with a queue.

## A function that calls itself

Every recursive function has a **base case**, which it answers directly, and a **step**, which moves closer to the base
case:

```clojure
(defn sum-to [n]
  (if (zero? n)
    0                          ; base case
    (+ n (sum-to (dec n)))))   ; step: a smaller problem

(sum-to 10)       ; => 55
```

Each call has to wait for the call inside it to finish before it can do its `+`. The waiting calls pile up on the **stack**,
and the stack is not large: a few thousand levels are fine, but not a million.

```clojure
(sum-to 1000000)   ; throws StackOverflowError
```

## loop and recur

The way out is to change the shape of the computation so that nothing waits. Carry the result-so-far along in an extra
value, called an **accumulator**, and use `recur` to go round again:

```clojure
(defn sum-to [n]
  (loop [i n
         total 0]
    (if (zero? i)
      total
      (recur (dec i) (+ total i)))))

(sum-to 1000000)    ; => 500000500000
```

`loop` sets up the starting values, and `recur` jumps back to the `loop` with new values. Nothing piles up, because
`recur` is not a function call: it is a jump. Without a `loop`, `recur` jumps back to the start of the function itself and
rebinds its parameters.

## Tail position

`recur` only works if it is the **very last thing** done: its result must be the result of the whole function, with no
work left to do afterwards. That place is called the *tail position*. The compiler checks this for you:

```clojure
(defn factorial [n]
  (if (zero? n) 1 (* n (recur (dec n)))))   ; throws: Can only recur from tail position
```

Here the `*` still has work to do after the `recur`, so it is not in tail position. The fix is the same accumulator trick
as before. The branches of an `if`, `cond`, `when` or `let` body are in tail position when the whole form is. The
arguments to a function are not.

A factorial grows past the largest `long` very quickly. Clojure would rather throw than give a wrong answer, and offers
versions of the arithmetic functions with a quote that switch to big integers when they need to:

```clojure
(* Long/MAX_VALUE 2)     ; throws ArithmeticException
(*' Long/MAX_VALUE 2)    ; => 18446744073709551614N
```

## Recursion that follows the data

Plain recursion is the right tool when the data itself is nested, because the depth of the recursion is only as deep as
the nesting. Here a "tree" is a vector whose items may be vectors too:

```clojure
(defn count-leaves [tree]
  (if (sequential? tree)
    (reduce + 0 (map count-leaves tree))
    1))

(count-leaves [1 [2 3] [[4] 5]])   ; => 5
```

For simple walks you don't even need to write the recursion. `tree-seq` turns a tree into a lazy sequence of all its nodes:

```clojure
(remove sequential? (tree-seq sequential? seq [1 [2 3] [[4] 5]]))   ; => (1 2 3 4 5)
```

## Functions that call each other

Sometimes two functions take turns. Since a function must exist before another one can call it, use `declare` to announce
the second name in advance:

```clojure
(declare odd-steps?)
(defn even-steps? [n] (if (zero? n) true (odd-steps? (dec n))))
(defn odd-steps? [n] (if (zero? n) false (even-steps? (dec n))))

(even-steps? 10)    ; => true
```

This has the stack problem again, and `recur` can't help, because it can only jump within one function. The answer is
`trampoline`. Instead of making the next call, each function **returns** a function that would make it. `trampoline` keeps
calling whatever it gets back until it gets something that is not a function:

```clojure
(defn parity [n]
  (letfn [(ev [k] (if (zero? k) :even #(od (dec k))))
          (od [k] (if (zero? k) :odd #(ev (dec k))))]
    (trampoline ev n)))

(parity 1000001)    ; => :odd
```

`letfn` defines local functions that can see each other, so no `declare` is needed. Because `trampoline` stops at the first
value that is not a function, the final answer itself can't be a function.

## Searching with a queue

Recursion and the collections from the last lesson come together in search. To find everything reachable from a starting
point in a graph, keep a **queue** of places still to visit and a **set** of places already seen, and `recur` until the
queue is empty:

```clojure
(def roads {:a [:b :c] :b [:d] :c [:d] :d []})

(defn reachable [graph start]
  (loop [queue (conj clojure.lang.PersistentQueue/EMPTY start)
         seen #{start}]
    (if (empty? queue)
      seen
      (let [fresh (remove seen (graph (peek queue)))]
        (recur (into (pop queue) fresh) (into seen fresh))))))

(reachable roads :b)    ; => #{:b :d}
(reachable roads :a)    ; => #{:a :b :c :d}
```

Because a queue hands out the oldest entries first, this visits places in order of distance from the start. That is
called **breadth-first search**, and the last exercise uses it to find the shortest way through a maze.

## When not to recurse

Most loops over a collection are a `map`, `filter` or `reduce`, and those say what they do more clearly than a `loop` does.
Reach for recursion when the data is nested, when you are searching, or when you have a set of states that hand over to each
other.

## Summary

A recursive function needs a base case and a step. Plain recursion uses the stack, which is fine for nested data and not
for long loops. `loop` and `recur` loop without the stack, but `recur` must be in tail position, so carry an accumulator.
`trampoline` does the same for functions that call each other. A queue and a set of seen places make a breadth-first search.
