**Tools:** `::name` is a keyword in the current namespace. `namespace` and `name` take a keyword (or symbol) apart.

```clojure
(def k ::size)
(namespace k)    ; => the current namespace, as a string
(name k)         ; => "size"
```

## Steps

1. `my-key` is `def` of `::colour`.
2. Two colons: one colon would give a plain `:colour`.
