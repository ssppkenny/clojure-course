**Tools:** `iterate`, `partition`, `filter`, `first`, `second`, `abs`.

```clojure
(partition 2 1 [1 2 3])                       ; => ((1 2) (2 3))
(abs (- 3 5))                                 ; => 2
(second '(0.5 0.25))                          ; => 0.25
```

## Steps

1. The pairs: `(partition 2 1 (iterate f x))`.
2. The test for a pair `[a b]`: `(fn [[a b]] (< (abs (- a b)) tol))`.
3. `(second (first (filter test pairs)))`.
