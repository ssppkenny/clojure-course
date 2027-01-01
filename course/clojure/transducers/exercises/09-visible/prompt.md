Write `visible`. It takes `stock`, a **map** from an item name (keyword) to a count (number). It returns a **map** that has only the items whose count is **above 0**, and whose keys are the names as **strings** (`:screws` becomes `"screws"`).

A map gives its entries as `[key value]` pairs, so the two steps take a pair apart with `(fn [[k n]] ...)`: first `(filter ...)` keeps the pairs whose count is above 0, then `(map ...)` returns a **new pair** `[(name k) n]`. `into {}` turns the pairs back into a map.

```clojure example
(visible {:screws 120 :nails 0 :glue 4})
; => {"screws" 120, "glue" 4}

(visible {:a 0})
; => {}

(into {} (filter (fn [[k n]] (pos? n))) {:a 1 :b 0})
; => {:a 1}
```
