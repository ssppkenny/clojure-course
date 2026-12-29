Write `spend-by-customer`. It takes `orders`, a **vector of maps**, each like `{:customer "Ann" :total 12}`. It returns a **map** from each customer name (a string) to the **sum of the `:total`** of that customer's orders. With no orders it returns `{}`.

Do it in two steps. First `group-by` sorts the orders into groups: `(group-by :customer orders)` is a map from customer to the **vector of that customer's orders**. Then `update-vals` replaces each vector with a number: your function receives one vector of orders and must return the sum of their totals.

```clojure example
(spend-by-customer [{:customer "Ann" :total 12} {:customer "Bo" :total 5} {:customer "Ann" :total 8}])
; => {"Ann" 20, "Bo" 5}

(spend-by-customer [])
; => {}

(group-by :customer [{:customer "Ann" :total 12} {:customer "Bo" :total 5} {:customer "Ann" :total 8}])
; => {"Ann" [{:customer "Ann", :total 12} {:customer "Ann", :total 8}], "Bo" [{:customer "Bo", :total 5}]}

(map :total [{:customer "Ann" :total 12} {:customer "Ann" :total 8}])
; => (12 8)
```
