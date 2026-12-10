**Tools:** `(drop-while pred coll)` drops items from the front as long as `pred` is true. `dedupe` removes an item that is
the same as the one straight before it, but keeps later repeats.

```clojure
(drop-while odd? [1 3 4 5])    ; => (4 5)
(dedupe [1 1 2 1])             ; => (1 2 1)
```

## Steps

1. Start a `->>` pipeline with `readings`.
2. Drop the warm-up: `(drop-while #(< % 15))`.
3. Then `dedupe`, then `vec`.
