Write `restock`. It takes `inv` (a **map** from item name to a number), `item` (a keyword) and `n` (a number). It returns a **new map** in which the count of `item` is `n` higher. If `item` is not in the map yet (or holds `nil`), it starts from `0`.

Use `update`, because the new value depends on the old one. The trap: `update` gives the old value `nil` when the key is missing, and `(+ nil 5)` is an error. `fnil` fixes that.

```clojure example
(restock {:screws 10} :screws 5)
; => {:screws 15}

(restock {:screws 10} :nails 5)
; => {:screws 10, :nails 5}

(restock {} :glue 1)
; => {:glue 1}

((fnil + 0) nil 5)
; => 5
```
