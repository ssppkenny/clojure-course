**Tools:** `(future (f x))` starts work in another thread. `map` is lazy: it creates nothing until its result is read.
`doall` forces a lazy sequence right now. `deref` gets a future's value.

```clojure
(doall (map #(future (inc %)) [1 2 3]))     ; three futures, all started
(map deref [(future 1) (future 2)])         ; => (1 2)
```

## Steps

1. Define `parallel-map` with two parameters, `f` and `coll`.
2. In a `let`, make the jobs: `(doall (map (fn [x] (future (f x))) coll))`. The `doall` starts them all now.
3. Then `(map deref jobs)` for the results.
