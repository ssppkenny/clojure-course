**Tools:** `map-indexed` pairs each column with its row, `every?` tests all of them, and `abs`. A queen at column `c`, row `r`
attacks the new one on a diagonal when `(abs (- r row))` equals `(- new-col c)`.

```clojure
(map-indexed vector [7 9])    ; => ([0 7] [1 9])
```

## Steps

1. The new column is `(count placed)`.
2. For every `[c r]` from `(map-indexed vector placed)`, check `(not= r row)` and `(not= (abs (- r row)) (- col c))`.
