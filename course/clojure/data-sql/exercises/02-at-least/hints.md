**Tools:** a condition is `[operator column value]`.

```clojure
{:select [:name] :from [:fruit] :where [:>= :price 4]}
```

## Steps

1. Select `:id` from `:orders`.
2. The condition is `[:>= :amount minimum]`.
