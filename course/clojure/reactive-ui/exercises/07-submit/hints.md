**Tools:** `if`, `empty?`, `update`, `assoc`, `conj`.

```clojure
(-> {:xs [1]} (update :xs conj 2) (assoc :f 0))      ; => {:xs [1 2], :f 0}
```

## Steps

1. `(errors (:form db))` is the list of errors.
2. If it is empty: `(-> db (update :players conj (:form db)) (assoc :form empty-form))`.
3. Otherwise return `db`.
