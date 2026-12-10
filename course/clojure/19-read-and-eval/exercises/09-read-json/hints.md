**Tools:** `(json/read-str s :key-fn keyword)` reads JSON with keyword keys. `update` changes one value of a map, `keyword`
turns a string into a keyword, and `set` turns a vector into a set.

```clojure
(update {:a "x"} :a keyword)    ; => {:a :x}
```

## Steps

1. Read the string with `json/read-str` and `:key-fn keyword`.
2. Then `(update :status keyword)` and `(update :items set)`. A `->` pipeline reads well.
