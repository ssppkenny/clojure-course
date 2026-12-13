**Tools:** the first argument of `transduce` can pull the field out: `(map key)`.

```clojure
(transduce (map :a) + 0 [{:a 1} {:a 2}])    ; => 3
```

## Steps

1. Use `(map k)` as the transformation.
2. Use `k/mean` as the statistic.
