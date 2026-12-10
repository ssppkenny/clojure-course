**Tools:** `(partition-by identity coll)` splits the collection into runs of equal values. `count` and `max` finish the job,
and `(reduce max 0 ...)` copes with no runs at all.

```clojure
(partition-by identity [1 1 2 1])    ; => ((1 1) (2) (1))
```

## Steps

1. Split into runs with `(partition-by identity coll)`.
2. Count each run with `(map count ...)`.
3. Take the largest with `(reduce max 0 ...)`.
