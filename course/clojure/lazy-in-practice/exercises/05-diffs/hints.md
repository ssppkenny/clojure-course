**Tools:** `mapv`, `rest`, `-`.

```clojure
(mapv + [1 2 3] [10 20 30])         ; => [11 22 33]      two collections, one item from each
(rest [1 2 3])                      ; => (2 3)
(rest [])                           ; => ()
```

## Steps

1. The two collections: `(rest xs)` and `xs`.
2. The function is `-`: the later item minus the earlier one.
3. `(mapv - (rest xs) xs)`.
