Write `forget-phone`. It takes `user`, a **map** such as `{:name "Ann" :profile {:age 30 :phone "555"}}`, and returns it **without** the `:phone` inside `:profile`.

There is no `dissoc-in`. Use `update` on the `:profile` key, with `dissoc` as the function: `(update user :profile dissoc :phone)` calls `(dissoc old-profile :phone)`.

One trap: if the user has **no** `:profile`, `update` still adds the key, with the value `nil`. Your function must return such a user **unchanged**. Check with `contains?` first.

```clojure example
(forget-phone {:name "Ann" :profile {:age 30 :phone "555"}})
; => {:name "Ann", :profile {:age 30}}

(forget-phone {:name "Bo"})
; => {:name "Bo"}

(update {:name "Bo"} :profile dissoc :phone)
; => {:name "Bo", :profile nil}
```
