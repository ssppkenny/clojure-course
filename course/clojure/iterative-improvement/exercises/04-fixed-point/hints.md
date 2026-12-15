**Tools:** `iterate`, `(partition 2 1 coll)` for neighbouring pairs, and `some`, which returns the first non-`nil` result.

```clojure
(some #(when (> % 2) (* % 10)) [1 2 3 4])    ; => 30
```

## Steps

1. Start with `(iterate f start)`.
2. Pair up neighbours with `(partition 2 1)`.
3. For each pair `[a b]`, return `b` when `(< (abs (- a b)) tolerance)`, otherwise `nil`. Wrap that in `some`.
