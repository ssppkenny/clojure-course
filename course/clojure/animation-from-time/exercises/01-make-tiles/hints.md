**Tools:** `for` with two bindings, `range`, `vec`.

```clojure
(for [r (range 2) c (range 3)] [r c])      ; => ([0 0] [0 1] [0 2] [1 0] [1 1] [1 2])
(/ 10 2.0)                                 ; => 5.0
```

## Steps

1. `(for [r (range rows) c (range cols)] ...)`: the last binding changes fastest, so the columns go from left to right.
2. For each cell make the map `{:col c :row r :cx ... :cy ...}`.
3. The centre: `(+ (* c size) (/ size 2.0))`.
4. Wrap it in `vec`.
