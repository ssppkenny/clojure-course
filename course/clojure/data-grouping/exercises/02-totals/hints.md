**Tools:** inside `aggregate`, `%` is the dataset of one group, so `(reduce + (% :amount))` sums it. The result can be
sorted with `tc/order-by`.

## Steps

1. Group by `[:customer]` and aggregate `{:total #(reduce + (% :amount))}`.
2. Then `(tc/order-by :total :desc)`.
