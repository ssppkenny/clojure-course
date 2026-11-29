**Tools:** `gen/string-alphanumeric` generates strings (sometimes empty). `(gen/such-that seq g)` keeps non-empty
values of `g`. `(gen/elements coll)` picks one of the items. `(gen/hash-map :k g1 :j g2)` generates maps with those keys.
`gen/s-pos-int` generates numbers from 1 up.

```clojure
(def name-gen (gen/such-that seq gen/string-alphanumeric))
(def pet-gen (gen/hash-map :name name-gen :legs gen/s-pos-int))
(gen/sample pet-gen 3)
```

## Steps

1. Define `name-gen` with `gen/such-that` and `seq`.
2. For the light use `(gen/elements ["sun" "shade" "part-shade"])`, and for the height `gen/s-pos-int`.
3. Define `plant-gen` with `gen/hash-map`, pairing each key with its generator.
