**Tools:** `(k/correlation fx fy)` is a statistic; the keys themselves can be the two functions.

## Steps

1. Compute the correlation with `(transduce identity (k/correlation a b) records)`.
2. Compare its `abs` value with `0.8`.
