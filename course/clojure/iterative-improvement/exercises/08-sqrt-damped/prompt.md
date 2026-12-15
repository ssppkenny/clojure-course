`fixed-point` and `average-damp` are already defined. The square root of `x` is a fixed point of `y -> x / y`, but that
function alone just jumps between two values. Write `sqrt-damped`, which finds the square root of `x` as a fixed point of
the **damped** version, starting from `1.0` with the tolerance `1e-9`.
