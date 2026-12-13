**Tools:** `tc/select-rows`, `tc/order-by` and `tc/select-columns`, chained with `->`.

## Steps

1. Start with `(-> ds`.
2. Select the rows where `(= "Oslo" (:city %))`.
3. Order by `:age`, then `(tc/select-columns [:name :age])`.
