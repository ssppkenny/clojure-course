**Tools:** an atom can hold any value, such as a map. `(swap! a f arg ...)` calls `(f old-value arg ...)` for the new
value, so `(swap! plants assoc name plant)` adds an entry. `dissoc` removes one, and `(get @plants name)` looks one up.

```clojure
(def stock (atom {}))
(swap! stock assoc "Tea" 3)
(swap! stock dissoc "Tea")
(get @stock "Tea")
```

## Steps

1. `plants` is `(def plants (atom {}))`.
2. `add-plant`: take the name out of the plant with destructuring or `(:name plant)`, then `(swap! plants assoc name plant)`.
3. `remove-plant`: `(swap! plants dissoc name)`.
4. `find-plant`: `(get @plants name)`. Note the `@`.
