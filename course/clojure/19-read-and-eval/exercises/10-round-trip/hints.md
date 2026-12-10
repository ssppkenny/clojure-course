**Tools:** after reading with keyword keys, the kind is a string, the tags are a vector and the time is a string.
`keyword`, `set` and `java.time.Instant/parse` turn them back.

```clojure
(java.time.Instant/parse "1970-01-01T00:00:00Z")    ; an Instant, printed as #object[java.time.Instant ...]
```

## Steps

1. Read with `(json/read-str text :key-fn keyword)`.
2. Then `(update :kind keyword)`, `(update :tags set)` and `(update :at #(java.time.Instant/parse %))`.
