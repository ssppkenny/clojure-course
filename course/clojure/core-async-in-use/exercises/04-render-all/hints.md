**Tools:** `into` with `comp`, `mapcat`, `distinct`, `mapv`, destructuring `[c p]`.

```clojure
(into [] (comp (mapcat (fn [[c p]] ((:query c) p))) (distinct)) items)
((:render c) p data)        ; a component's render, with its params and the data
```

## Steps

1. The queries: for each `[component params]`, call `((:query component) params)`. `mapcat` joins the vectors. `distinct` removes repeats. Put the results in a vector with `into`.
2. Call `(fetch queries)` once and keep the data map.
3. `mapv` over the items: `((:render component) params data)`.
