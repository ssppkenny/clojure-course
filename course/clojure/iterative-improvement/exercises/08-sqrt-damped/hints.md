**Tools:** `(fixed-point f start tolerance)` and `(average-damp f)`.

## Steps

1. The function to damp is `#(/ x %)`.
2. Call `fixed-point` with the damped function, `1.0` and `1e-9`.
