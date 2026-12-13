**Tools:** `(tc/order-by ds :col :desc)`, `(tc/head ds n)`, and `(ds :name)` for a column.

```clojure
(-> ds (tc/order-by :x) (tc/head 3))
```

## Steps

1. Chain with `->`: order by `:age` descending, then take the head.
2. Take the `:name` column of the result and make it a vector with `vec`.
