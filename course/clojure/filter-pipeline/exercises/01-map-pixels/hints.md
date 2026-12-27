**Tools:** destructuring `[r g b]`, `Math/round`, `long`, `mapv` inside `mapv`.

```clojure
(mapv #(mapv inc %) [[1 2] [3 4]])        ; => [[2 3] [4 5]]
(long (Math/round 76.245))                ; => 76
```

## Steps

1. `luma`: take `r g b` in the argument list and add the three products.
2. Round it, and make it a `long`.
3. `map-pixels`: for each row, `(mapv f row)`; for the frame, `mapv` over the rows.
