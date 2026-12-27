**Tools:** `reductions`, `vec`.

```clojure
(reductions + 0 [1 2 3])        ; => (0 1 3 6)
(vec (reductions + 0 []))       ; => [0]
```

## Steps

1. `(reductions update-state init events)` is like `reduce`, but it keeps every step.
2. Make it a vector with `vec`.
