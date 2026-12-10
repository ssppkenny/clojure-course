**Tools:** `(cons x coll)` puts `x` in front. `(mapcat f coll)` calls `f` on each item and joins the resulting sequences, and
it treats a missing (`nil`) collection as empty.

```clojure
(mapcat (fn [n] [n n]) [1 2])   ; => (1 1 2 2)
```

## Steps

1. The result starts with `(:name person)`.
2. After it come the names under each report: `(mapcat all-names (:reports person))`.
3. Join them with `cons`.
