**Tools:** comparing with `nil` becomes `IS NULL`. Sorting is `:order-by [[column :asc]]`.

## Steps

1. The condition is `[:= :shipped nil]`.
2. Sort with `:order-by [[:id :asc]]`.
