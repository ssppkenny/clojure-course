Write `retire`. It takes `inv` (a **map**) and `items` (a **vector of keys**, for example `[:nails :glue]`). It returns a new map without any of those keys. Keys that are not in the map are simply ignored.

The trap: `dissoc` wants the keys as **separate arguments**, `(dissoc inv :nails :glue)`, but here the keys come in a vector. `apply` unpacks a vector into separate arguments.

```clojure example
(retire {:screws 120 :nails 0 :glue 4} [:nails :glue])
; => {:screws 120}

(retire {:screws 120} [])
; => {:screws 120}

(retire {:screws 120} [:tape])
; => {:screws 120}

(apply dissoc {:a 1 :b 2 :c 3} [:a :c])
; => {:b 2}
```
