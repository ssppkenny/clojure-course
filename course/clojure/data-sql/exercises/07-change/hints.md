**Tools:**

```clojure
{:insert-into :fruit :values [{:name "fig" :price 7}]}
{:update :fruit :set {:price 6} :where [:= :name "fig"]}
```

## Steps

1. `add-order`: `:insert-into :orders` with one map in `:values`.
2. `ship`: `:update :orders`, `:set {:shipped date}`, and a `:where` on `:id`.
