**Tools:** a query map can be the value in a condition. `[[[:avg :amount]]]` as `:select` asks for just the average.

## Steps

1. First write the inner query for the average.
2. Use it as the value in `[:> :amount ...]`.
