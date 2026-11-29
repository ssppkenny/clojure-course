**Tools:** `(ns-map 'some-ns)` returns a map from symbols to vars (or classes) for everything the namespace knows.
`contains?` asks whether a map has a key.

```clojure
(contains? (ns-map 'user) 'str)     ; => true
```

## Steps

1. Stay under `(ns inspector)`.
2. Define `knows?` with two parameters, `ns-sym` and `sym`.
3. Ask `contains?` whether `(ns-map ns-sym)` has the key `sym`.
