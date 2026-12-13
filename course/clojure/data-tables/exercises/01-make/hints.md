**Tools:** `tc/dataset` accepts a map from column name to the values of that column.

```clojure
(tc/dataset {:x [1 2] :y [3 4]})    ; two columns, two rows
```

## Steps

1. Call `tc/dataset` with a map.
2. Its keys are `:item` and `:count`, and its values are the two vectors.
