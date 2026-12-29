Write `to-cents`. It takes `prices`, a **map** from item name (keyword) to a price in **dollars** (a decimal number such as `1.5`). It returns a map with the **same keys**, where each value is the price in **cents**, rounded to a whole number: `1.5` becomes `150`.

Do not walk through the entries by hand. `update-vals` is made for this: `(update-vals map f)` calls `f` on every value and keeps the keys. Careful: the map comes **first**, the function second. For the function, `(Math/round x)` rounds a decimal to a whole number.

```clojure example
(to-cents {:tea 1.5 :cake 2.25})
; => {:tea 150, :cake 225}

(to-cents {:bun 0.7 :roll 1.1})
; => {:bun 70, :roll 110}

(update-vals {:a 1 :b 2} inc)
; => {:a 2, :b 3}

(Math/round 2.6)
; => 3
```
