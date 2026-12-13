**Tools:** `:group-by [:column]`, and `:order-by` can use the name you gave a result.

## Steps

1. Select `:customer` and `[[:sum :amount] :total]`.
2. Group by `:customer`.
3. Order by `:total`, descending.
