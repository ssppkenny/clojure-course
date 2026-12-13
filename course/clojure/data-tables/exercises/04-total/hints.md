**Tools:** `(tc/map-columns ds new-name [source-columns] f)`.

```clojure
(tc/map-columns ds :sum [:a :b] +)
```

## Steps

1. The new column is `:total`.
2. The source columns are `[:qty :price]`, and the function is `*`.
