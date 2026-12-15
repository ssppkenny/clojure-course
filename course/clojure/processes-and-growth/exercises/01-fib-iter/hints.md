**Tools:** `loop` with two numbers `a` and `b` that hold the current and the next Fibonacci number, and a counter.

```clojure
(loop [a 0, b 1, i 3] ...)    ; a and b move one step each time round
```

## Steps

1. Start with `a` = 0, `b` = 1 and the counter `i` = `n`.
2. When `i` is zero, the answer is `a`.
3. Otherwise `recur` with `b`, `(+ a b)` and `(dec i)`.
