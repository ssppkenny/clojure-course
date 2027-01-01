**Tools:** `comp`, `cat`, `partition-all` (with one argument).

```clojure
(into [] cat [[1 2] [3]])                    ; => [1 2 3]      join the chunks
(into [] (partition-all 2) [1 2 3 4 5])      ; => [[1 2] [3 4] [5]]
(into [] (comp cat (partition-all 2)) [[1] [2 3]])
; => [[1 2] [3]]
```

## Steps

1. `cat` is itself a step: it takes each chunk and passes on its items, one at a time.
2. `(partition-all n)` collects the items into groups of `n`.
3. Join them with `comp`, in the order the items travel: first `cat`, then `partition-all`.
