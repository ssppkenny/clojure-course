**Tools:** `into`, `partition-all`.

```clojure
(into [] (partition-all 2) [1 2 3])     ; => [[1 2] [3]]
```

## Steps

1. The step is `(partition-all n)`.
2. `(into [] step xs)`.
