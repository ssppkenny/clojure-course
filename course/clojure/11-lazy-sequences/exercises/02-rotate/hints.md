**Tools:** `(cycle coll)` returns an infinite lazy sequence of the items of `coll`,
repeated forever. `take` cuts it down.

```clojure
(take 5 (cycle [:a :b]))     ; => (:a :b :a :b :a)
```

## Steps

1. Define `rotate` with two parameters: `n` and `coll`.
2. Return `(take n (cycle coll))`.
