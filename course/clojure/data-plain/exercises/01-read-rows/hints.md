**Tools:** `csv/read-csv` gives vectors of strings. `(zipmap keys vals)` makes a map. `mapv` returns a vector.

```clojure
(zipmap [:a :b] ["1" "2"])    ; => {:a "1", :b "2"}
```

## Steps

1. Read the table with `(csv/read-csv text)`.
2. Make the keys from the first row: `(map keyword (first table))`.
3. For each of the other rows: `(mapv #(zipmap header %) (rest table))`.
