**Tools:** `(k/simple-linear-regression fx fy)` fits the line; `(p/measure line x)` predicts.

## Steps

1. Fit the line with `transduce` and `(k/simple-linear-regression :m2 :rent)`.
2. Ask it for the value at `size` with `p/measure`.
