**Tools:** `map->Record` copies the entries whose keys match the field names. Other keys are kept as **extras**, and the
fields left unmatched are `nil`. A record's `count` shows how many entries it has.

```clojure
(defrecord Pet [name legs])
(map->Pet {:nick "Rex" :legs 4})     ; => name is nil, plus an extra :nick
```

## Steps

1. Run `(count mint)` and `(:name mint)`: six entries, and `nil`.
2. The record's fields are `name`, `light` and `height`.
3. Rename the keys of the map: `:plant-name` becomes `:name`, `:sun` becomes `:light`, `:cm` becomes `:height`.
