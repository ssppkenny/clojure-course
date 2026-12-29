Write `stock-status`. It takes two things: `inv`, a **map** from an item name (a keyword) to a count (a number, or `nil` when nobody has counted yet), and `item`, a **keyword**. It returns one of three keywords:

- `:unlisted` when `inv` has **no key** `item` at all,
- `:empty` when the key is there and its value is `nil` or `0`,
- `:in-stock` in every other case.

The trap: `(get inv :glue)` gives `nil` both when `:glue` is missing and when `:glue` is present with the value `nil`. To tell these two apart you must ask about the **key**, not the value.

```clojure example
(stock-status {:screws 120 :nails 0 :glue nil} :screws)
; => :in-stock

(stock-status {:screws 120 :nails 0 :glue nil} :nails)
; => :empty

(stock-status {:screws 120 :nails 0 :glue nil} :glue)
; => :empty

(stock-status {:screws 120 :nails 0 :glue nil} :tape)
; => :unlisted
```
