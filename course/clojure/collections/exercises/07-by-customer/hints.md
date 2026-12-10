**Tools:** `(group-by :customer orders)` gives a map from each customer to a vector of their orders. `update-vals` applies a
function to every value of a map. `(apply max numbers)` is the largest number.

```clojure
(update-vals {:a [1 5] :b [2]} #(apply max %))   ; => {:a 5, :b 2}
```

## Steps

1. Group the orders with `(group-by :customer orders)`.
2. Use `update-vals` with a function that takes a group of orders.
3. That function is `(fn [group] (apply max (map :total group)))`.
