**Tools:** `(sort-by val > m)` sorts the entries of a map by value, largest first. `key` gets the name from an entry.

```clojure
(map key (sort-by val > {:a 1 :b 2}))    ; => (:b :a)
```

## Steps

1. Start a `->>` pipeline with `revenue`.
2. Sort with `(sort-by val >)`, then `(take n)`.
3. Get the names with `(mapv key)`.
