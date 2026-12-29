Write `translate`. It takes `names`, a **map** from code (keyword) to a name (string), and `codes`, a **sequence of keywords**. It returns the **names** of the codes that are in the map, in the order of `codes`. A code that is **not** in the map is dropped from the result (not turned into `nil`).

You do not need to write a function for the lookup: **a map is a function of its keys**, so `names` can be given directly to `map` or `keep`. `(map names codes)` gives `nil` for an unknown code. `keep` is `map` that **drops** the `nil` results.

```clojure example
(translate {:r "red" :g "green" :b "blue"} [:r :x :g])
; => ("red" "green")

(map {:r "red" :g "green"} [:r :x :g])
; => ("red" nil "green")

(translate {:r "red"} [])
; => ()
```
