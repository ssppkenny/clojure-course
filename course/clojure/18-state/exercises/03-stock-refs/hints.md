**Tools:** `(ref value)` makes a ref. `(dosync body...)` is a transaction: all the changes happen together or not at all.
Inside it `(alter r f arg ...)` sets the ref to `(f old arg ...)`. `(fnil + 0)` is `+` that treats a missing (`nil`) value as 0.

```clojure
(def a (ref 0))
(def b (ref 0))
(dosync
  (alter a + 5)
  (alter b + 5))
```

## Steps

1. `stock` is `(ref {})` and `total-qty` is `(ref 0)`.
2. In `receive`, wrap **both** updates in one `dosync`.
3. First `(alter stock update item (fnil + 0) qty)`, then `(alter total-qty + qty)`.
