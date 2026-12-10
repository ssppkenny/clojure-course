**Tools:** `(filter pred)` and `(map f)` without a collection are transducers. `comp` combines them, running left to right.
`(transduce xf f init coll)` runs the items through `xf` and reduces them with `f`.

```clojure
(transduce (map inc) + 0 [1 2 3])    ; => 9
```

## Steps

1. `(def paid-totals (comp (filter :paid) (map :total)))`.
2. `paid-sum` is `(transduce paid-totals + 0 orders)`.
