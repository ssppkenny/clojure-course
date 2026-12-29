Write `only-big`. It takes `inv` (a **map** from item name to a number) and `n` (a number). It returns a **map** with only the entries whose count is **at least** `n`.

There is no `filter-map` function. `filter` works on the **pairs** of a map but gives you a sequence of pairs back, and a list of pairs is not a map. To turn the pairs into a map again, pour them into `{}` with `into`.

```clojure example
(only-big {:screws 120 :nails 0 :glue 4} 4)
; => {:screws 120, :glue 4}

(only-big {:screws 120 :nails 0 :glue 4} 1000)
; => {}

(filter (fn [[k v]] (>= v 4)) {:screws 120 :nails 0 :glue 4})
; => ([:screws 120] [:glue 4])

(into {} [[:screws 120] [:glue 4]])
; => {:screws 120, :glue 4}
```
