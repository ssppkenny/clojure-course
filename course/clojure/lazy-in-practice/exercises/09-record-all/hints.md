**Tools:** `mapv`, `doall`, `doseq`.

```clojure
(mapv inc [1 2 3])                 ; => [2 3 4]      a vector, now
(count (doall (map inc [1 2])))    ; => 2            the same lazy sequence, forced
```

## Steps

1. `mapv` is `map` that produces a vector at once.
2. `(mapv record! xs)` does the work and returns the vector of results.
