**Tools:** join the tables as in Exercise 4. A `:where` may use a column from either table.

## Steps

1. Start `:from [[:orders :o]]` and join `[:customers :c]` on the two `customer` columns.
2. Add the condition `[:= :c.city city]` under `:where`.
3. Select `:o.id` and `:o.item`, ordered by `:o.id`.
