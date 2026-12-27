Write `linear`. It builds a **scale**: it takes a **domain** `[d0 d1]` and a **range** `[r0 r1]` (two vectors of two numbers each) and **returns a function**. That function takes a value `v` (a number) and returns a **double**: the position of `v` in the range, when `d0` is mapped to `r0` and `d1` to `r1`. The formula is `r0 + (r1 − r0) × (v − d0) / (d1 − d0)`. Divide with a double (`(double (- d1 d0))`) so that the result is not a fraction.

The range can be **flipped** (`r0` bigger than `r1`): that is how a chart puts big values at the top, where `y` is small.

```clojure example
((linear [0 10] [0 100]) 5)
; => 50.0

((linear [0 10] [100 0]) 2.5)
; => 75.0

((linear [10 20] [0 1]) 15)
; => 0.5
```
