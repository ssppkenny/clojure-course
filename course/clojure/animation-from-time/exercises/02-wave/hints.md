**Tools:** `Math/sin`, `-`, `*`, `+`, `Math/PI`.

```clojure
(Math/sin 0)                          ; => 0.0
(Math/sin (/ Math/PI 2))              ; => 1.0
```

## Steps

1. The angle is `(- t phase)`.
2. `(+ 1.0 (* 0.5 (Math/sin angle)))`.
