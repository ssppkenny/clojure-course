**Tools:** `:left-join` keeps every row of the first table. `[:count :o.id]` counts only rows that have an order, while
`[:count :*]` would count the empty row too.

## Steps

1. Start `:from` the customers, and `:left-join` the orders.
2. Count `:o.id`, and group by `:c.customer`.
3. Order by `:c.customer`.
