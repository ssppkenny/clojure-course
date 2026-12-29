**Tools:** `group-by`, `update-vals`, `map`, `reduce` (or `apply +`).

```clojure
(group-by even? [1 2 3 4])                 ; => {false [1 3], true [2 4]}
(update-vals {:a [1 2] :b [3]} count)      ; => {:a 2, :b 1}
(reduce + (map :total [{:total 1} {:total 2}]))   ; => 3
```

## Steps

1. Group: `(group-by :customer orders)`.
2. A function for one group: take the `:total` of each order, then add them: `(fn [group] (reduce + (map :total group)))`.
3. `(update-vals groups that-function)`.
