**Tools:** `:from [[:orders :o]]` and `:join [[:customers :c] [:= :o.customer :c.customer]]`.

## Steps

1. Give the tables the aliases `:o` and `:c`.
2. Join on the two `customer` columns.
3. Select `:o.id` and `:c.city`, ordered by `:o.id`.
