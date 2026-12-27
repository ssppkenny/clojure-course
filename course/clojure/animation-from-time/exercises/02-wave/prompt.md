Write `wave`. It takes two numbers, a time `t` and a `phase` (both in radians), and returns a **double**: `1 + 0.5 × sin(t − phase)`. The result is always between 0.5 and 1.5: it is a scale, 1.0 is the normal size. In Clojure, the sine is `(Math/sin x)`, and `Math/PI` is the number π.

```clojure example
(wave 0.0 0.0)
; => 1.0

(wave (/ Math/PI 2) 0.0)
; => 1.5

(wave 0.0 (/ Math/PI 2))
; => 0.5
```
