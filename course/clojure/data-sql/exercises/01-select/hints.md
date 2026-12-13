**Tools:** `:select` takes a vector of columns, `:from` a vector with the table.

```clojure
{:select [:name] :from [:fruit]}
```

To see the rows, add `(run (items-and-amounts))` under your code and press Run.

## Steps

1. Return a map with `:select` and `:from`.
2. The columns are `:item` and `:amount`, the table is `:orders`.
