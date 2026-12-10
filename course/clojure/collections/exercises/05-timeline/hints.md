**Tools:** `(into (sorted-map) pairs)` builds a sorted map from `[key value]` pairs. `(subseq sorted-map >= k)` returns the
entries whose key is at least `k`, in order, and `vals` or `(map val ...)` takes the values out.

```clojure
(subseq (sorted-map 1 :a 2 :b 3 :c) >= 2)    ; => ([2 :b] [3 :c])
```

## Steps

1. In `timeline`, turn each event into a pair: `(map (juxt :year :what) events)`, or with an `fn`.
2. Pour the pairs into `(sorted-map)` with `into`.
3. `since` is `(mapv val (subseq tl >= year))`.
