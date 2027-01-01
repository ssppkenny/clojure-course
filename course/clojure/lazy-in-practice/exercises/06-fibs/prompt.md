Write `fibs`. It takes **no arguments** and returns an **endless lazy sequence** of the Fibonacci numbers: `0 1 1 2 3 5 8 13 ...` (each item is the sum of the two before it).

It is a function, not a `def`, on purpose: a `def` of an endless sequence keeps every item you ever read in memory. With a function, every caller gets a fresh sequence.

The easy way uses `iterate` on **pairs**: start with the pair `[0 1]`. The function takes `[a b]` and returns the next pair `[b (+ a b)]`. The pairs are `[0 1] [1 1] [1 2] [2 3] ...`: the first number of every pair is the Fibonacci number. `(map first pairs)` picks them.

```clojure example
(take 10 (fibs))
; => (0 1 1 2 3 5 8 13 21 34)

(take 4 (iterate (fn [[a b]] [b (+ a b)]) [0 1]))
; => ([0 1] [1 1] [1 2] [2 3])

(nth (fibs) 50)
; => 12586269025
```
