Write `split-stock`. It takes `inv` (a **map**) and `wanted` (a **vector of keys**). It returns a **vector of two maps**: first the entries of `inv` whose key is in `wanted`, then all the other entries. A wanted key that `inv` does not have is simply left out of the first map.

This uses the two opposite functions. `select-keys` says what to **keep**: `(select-keys map [keys])` takes the keys in a vector. `dissoc` says what to **remove**, and takes its keys as separate arguments, so you need `apply` again.

```clojure example
(split-stock {:screws 120 :nails 0 :glue 4} [:glue :tape])
; => [{:glue 4} {:screws 120, :nails 0}]

(split-stock {:a 1} [])
; => [{} {:a 1}]

(select-keys {:a 1 :b 2} [:a :zzz])
; => {:a 1}
```
