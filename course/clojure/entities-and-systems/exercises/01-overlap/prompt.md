An **entity** is a map `{:x :y :w :h}`: the top-left corner `(x, y)` and the size (`w` wide, `h` high). Write `overlap?`. It takes **two entities** and returns `true` or `false`: whether the two boxes overlap.

They overlap when **each one starts before the other one ends**, in x **and** in y: `a.x < b.x + b.w` and `b.x < a.x + a.w`, and the same for `y` with `h`. Boxes that only touch on an edge do **not** overlap.

```clojure example
(overlap? {:x 0 :y 0 :w 2 :h 2} {:x 1 :y 1 :w 2 :h 2})
; => true

(overlap? {:x 0 :y 0 :w 2 :h 2} {:x 2 :y 0 :w 2 :h 2})
; => false

(overlap? {:x 0 :y 0 :w 2 :h 2} {:x 1 :y 5 :w 2 :h 2})
; => false
```
