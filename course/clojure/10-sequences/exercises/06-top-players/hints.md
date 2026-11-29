**Tools:** `sort-by`, `reverse`, `take`, `map`, `interpose` and `apply str`. `->>` threads a value through a series of
steps, placing it **last** in each call:

```clojure
(->> [3 1 2]
     sort
     reverse
     (take 2))      ; => (3 2)
```

## Steps

1. Start the `->>` with `players`.
2. Sort by score: `(sort-by :score)`, then `reverse` so the best come first.
3. Keep three: `(take 3)`. Pull out the names: `(map :name)`.
4. Add the separators: `(interpose " | ")`, and finish with `(apply str)`.
