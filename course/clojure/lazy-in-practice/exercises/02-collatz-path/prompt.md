`collatz` is already defined: `(collatz n)` is `n / 2` when `n` is even, and `3n + 1` when it is odd. If you apply it again and again to any positive whole number, you always end at `1` (nobody has proved this, but it has held for every number tried). Write `collatz-path`. It takes `n` and returns a **vector** of all the numbers on the way, from `n` itself **up to and including the `1`**.

`iterate` is the lazy loop: `(iterate collatz 6)` is the endless sequence `6 3 10 5 16 ...`. Use `take-while` to stop **before** the `1`, and then add the `1` to the end yourself.

```clojure example
(collatz-path 6)
; => [6 3 10 5 16 8 4 2 1]

(collatz-path 1)
; => [1]

(take 6 (iterate collatz 6))
; => (6 3 10 5 16 8)
```
