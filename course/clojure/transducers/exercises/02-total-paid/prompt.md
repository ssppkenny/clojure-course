Write `total-paid`. It takes `orders`, a **vector of maps** such as `{:paid? true :total 12}`, and returns the **sum of the `:total`** of the orders where `:paid?` is true. With no paid orders the answer is `0`.

Now the result is **one number**, not a collection, so `into` is not the runner. Use `transduce`. Its arguments are, in order: **the step**, **the reducing function** (here `+`), and **the collection**. With `+` there is no need for a starting value: `(+)` is `0`.

Two steps are needed: keep the paid orders, then take the totals. Join them with `comp`; the items go through **from left to right**.

```clojure example
(total-paid [{:paid? true :total 12} {:paid? false :total 5} {:paid? true :total 8}])
; => 20

(total-paid [])
; => 0

(transduce (map inc) + [1 2 3])
; => 9

(transduce (map inc) + 100 [1 2 3])
; => 109
```
