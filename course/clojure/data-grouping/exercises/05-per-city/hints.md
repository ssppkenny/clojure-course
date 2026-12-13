**Tools:** join, then group by `[:city]` and aggregate. `(into {} (map (juxt :city :total)) maps)` turns row maps into one
map.

```clojure
(into {} (map (juxt :k :v)) [{:k "a" :v 1}])    ; => {"a" 1}
```

## Steps

1. Inner-join `orders` and `customers` on `:customer`.
2. Group by `[:city]` and aggregate `{:total #(reduce + (% :amount))}`.
3. Get the rows with `(tc/rows :as-maps)` and build the map.
