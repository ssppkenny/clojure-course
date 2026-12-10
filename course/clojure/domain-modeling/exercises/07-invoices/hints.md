**Tools:** look entities up in the index maps by id, price each rental with `ride-cost`, then group and add up.
`(group-by :name ...)` followed by `update-vals` is one way. Building `[name cost]` pairs and using `(reduce (fn [m [n c]] (update m n (fnil + 0) c)) {} pairs)` is another.

```clojure
(update {} "Ana" (fnil + 0) 300)    ; => {"Ana" 300}
```

## Steps

1. For each rental, find `rider` and `bike` with `(riders (:rider r))` and `(bikes (:bike r))`.
2. Make a pair `[(:name rider) (ride-cost rider bike (:minutes r))]`.
3. Add the pairs up per name with `reduce` and `(fnil + 0)`.
