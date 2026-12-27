**Tools:** `swap!`, `get`, `first`, `throw`, `ex-info`, `@` on an atom.

```clojure
(def f (fn [db [_ n]] (take n (:items db))))
(f {:items [1 2 3]} [:first-n 2])      ; => (1 2)
```

## Steps

1. `reg-sub`: `(swap! sub-handlers assoc id f)`.
2. `subscribe`: look up `(first query)`; throw if there is none.
3. Otherwise call it with `@app-db` and `query`.
