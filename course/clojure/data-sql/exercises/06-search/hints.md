**Tools:** `cond->` applies a step only when its test is true, and `h/where` adds a condition to a query.

```clojure
(cond-> {:select [:name] :from [:fruit]}
  true (h/where [:> :price 3]))
```

## Steps

1. Start with `(cond-> {:select [:id] :from [:orders]}`.
2. When there is a `customer`, add `(h/where [:= :customer customer])`.
3. When there is a `min-amount`, add `(h/where [:>= :amount min-amount])`.
