Write `animate`. It takes five things: a `mode` (a keyword), a **vector of times** (numbers), the **vector of tiles**, the `mouse` (a vector `[mx my]`) and the number of columns `cols`. It returns a **vector of rendered frames**, one for each time, in the same order. A rendered frame is a vector of strings, as `render-frame` returns it.

There is no state to keep: each frame is computed from its time alone, with `frame` and then `render-frame`. Everything else is defined: `make-tiles`, `frame` and `render-frame`.

```clojure example
(animate :static [0.0 1.0] (make-tiles 2 2 10) [0.0 0.0] 2)
; => [["oo" "oo"] ["oo" "oo"]]

(animate :horizontal [0.0 1.5] (make-tiles 3 1 10) [5.0 0.0] 3)
; => [["o.."] ["@O:"]]

(animate :static [] (make-tiles 2 2 10) [0.0 0.0] 2)
; => []
```
