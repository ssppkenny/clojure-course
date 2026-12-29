Now combine what you know. Write `apply-orders`. It takes `inv`, a **map** from item name (keyword) to a count, and `orders`, a **vector of maps** like `{:item :screws :qty 10}`. A **positive** `:qty` is a delivery, a **negative** one is a sale. It returns the new stock **map**, in which:

1. every order has been applied to the count of its item (an item that is not in the map starts from `0`),
2. every item whose count is **not above 0** has been removed (this includes an item that was already `0` before any order).

Plan: first `reduce` over the orders with `inv` as the starting value, using `update` and `fnil` as in `tally`. Then remove the empty items by filtering the entries and pouring the result back into `{}`, as in `only-big`. A map can be destructured right in the parameters: `(fn [stock {:keys [item qty]}] ...)`.

```clojure example
(apply-orders {:screws 10 :nails 3} [{:item :screws :qty 10} {:item :screws :qty -5}])
; => {:screws 15, :nails 3}

(apply-orders {:screws 10 :nails 3} [{:item :nails :qty -3}])
; => {:screws 10}

(apply-orders {:screws 10} [{:item :glue :qty 4}])
; => {:screws 10, :glue 4}

(apply-orders {:screws 10 :nails 0} [])
; => {:screws 10}
```
