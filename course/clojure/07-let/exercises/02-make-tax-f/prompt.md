Write `make-tax-f`, with parameters `region` and `tax-rates` (a map from regions to rates such as `0.25`). It returns a
**function** of a `price` that gives the price plus tax: `(* price (+ 1 rate))`. Look up the region's rate **once**, in a
`let` outside the `fn`.
