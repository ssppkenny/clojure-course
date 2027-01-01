**Tools:** `reductions`, `rest`, `keep-indexed`, `first`, `inc`, `when`.

```clojure
(reductions + 0 [4 4 4])                                 ; => (0 4 8 12)
(rest (reductions + 0 [4 4 4]))                          ; => (4 8 12)
(keep-indexed (fn [i x] (when (> x 5) i)) [1 9 2 8])     ; => (1 3)
```

## Steps

1. The totals after each day: `(rest (reductions + 0 daily))`.
2. The function for `keep-indexed`: `(fn [i total] (when (>= total goal) (inc i)))`.
3. `(first (keep-indexed that-function totals))`.
