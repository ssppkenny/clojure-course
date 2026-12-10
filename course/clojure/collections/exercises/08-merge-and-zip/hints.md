**Tools:** `(zipmap keys values)` pairs the two up into a map. `(merge-with f m1 m2 ...)` merges maps and calls `f` on the two
values when a key is in more than one. `apply` passes a collection of maps as separate arguments.

```clojure
(zipmap [:x :y] [1 2])                    ; => {:x 1, :y 2}
(merge-with + {:a 1} {:a 2 :b 5})         ; => {:a 3, :b 5}
```

## Steps

1. `price-list` is `(zipmap names prices)`.
2. `combine-stock` takes `& warehouses`.
3. Its body is `(apply merge-with + warehouses)`.
