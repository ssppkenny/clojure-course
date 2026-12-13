**Tools:** `(tc/select-rows ds pred)`; the predicate gets one row as a map.

```clojure
(tc/select-rows ds #(pos? (:x %)))
```

## Steps

1. The dataset comes first, the predicate second.
2. The test on a row is `(>= (:age row) 18)`.
