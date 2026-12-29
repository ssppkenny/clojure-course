Write `relocate`. It takes `user` (a **map** shaped like `{:name "Ann" :profile {:age 30 :address {:city "Oslo"}}}`) and `city` (a **string**). It returns a new map in which the city, at the path `[:profile :address :city]`, is `city`. Everything else stays as it was. If a level of the path is missing, it is created.

`assoc-in` is `assoc` with a **path** instead of a single key: `(assoc-in map [k1 k2 k3] value)`.

```clojure example
(relocate {:name "Ann" :profile {:age 30 :address {:city "Oslo" :zip "0150"}}} "Rome")
; => {:name "Ann", :profile {:age 30, :address {:city "Rome", :zip "0150"}}}

(relocate {:name "Bo"} "Rome")
; => {:name "Bo", :profile {:address {:city "Rome"}}}

(assoc-in {} [:a :b :c] 1)
; => {:a {:b {:c 1}}}
```
