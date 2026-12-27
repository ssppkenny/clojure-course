`luma` (the brightness of a pixel) and `map-pixels` are defined. Write `filters`: a **map** from a filter name (a keyword) to a function. Each of those functions takes a **params map** (settings of the filter, for example `{:level 100}`) and returns **a function of one pixel**, that returns the new pixel `[r g b]`. So you call a filter in two steps: `(((:invert filters) {}) [10 20 30])`.

- `:invert`: every channel `c` becomes `255 − c`.
- `:grayscale`: the pixel becomes `[g g g]` where `g` is the `luma` of the pixel.
- `:threshold` (param `:level`): `[255 255 255]` if the `luma` of the pixel is **at least** `level`, otherwise `[0 0 0]`.
- `:brightness` (param `:amount`): `amount` is added to every channel, and each result is kept between 0 and 255. The amount may be negative.

```clojure example
(((:invert filters) {}) [10 20 30])
; => [245 235 225]

(((:grayscale filters) {}) [255 0 0])
; => [76 76 76]

(((:threshold filters) {:level 50}) [255 0 0])
; => [255 255 255]

(((:threshold filters) {:level 100}) [255 0 0])
; => [0 0 0]

(((:brightness filters) {:amount 50}) [10 20 250])
; => [60 70 255]

(((:brightness filters) {:amount -50}) [10 20 250])
; => [0 0 200]
```
