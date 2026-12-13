**Tools:** join the tables as before, then group by `:c.city`.

## Steps

1. Join `:orders` and `:customers`.
2. Select `:c.city` and `[[:sum :o.amount] :total]`.
3. Group by `:c.city` and order by `:total`.
