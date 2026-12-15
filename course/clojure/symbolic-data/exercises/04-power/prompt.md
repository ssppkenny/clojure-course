`make-sum`, `make-product` and a new `make-exp` (which builds `(** base n)` and simplifies the exponents 0 and 1) are already
defined. The starter holds `deriv` as in the last exercise. Extend it with the rule for a power: the derivative of `(** u n)`, where
`n` is a number, is `n * u^(n-1) * (derivative of u)`. Build it with `make-product` and `make-exp`.
