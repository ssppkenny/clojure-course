Write `combine-stock`. It takes two maps `a` and `b`, each from item name (keyword) to a count (number). It returns **one map** that has every item of both. When an item is in both maps, its count is the **sum** of the two counts.

`merge` would not do: it keeps only the second count. `merge-with` is the function where you say what happens on a clash, and **its function comes first**: `(merge-with f map1 map2)`.

```clojure example
(combine-stock {:screws 10 :nails 5} {:nails 20 :glue 1})
; => {:screws 10, :nails 25, :glue 1}

(combine-stock {} {:a 1})
; => {:a 1}

(merge {:a 1} {:a 5})
; => {:a 5}

(merge-with + {:a 1} {:a 5})
; => {:a 6}
```
