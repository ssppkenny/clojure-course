**Tools:** `map` and `for` produce lazy sequences: nothing happens until something
uses the result. `doseq` is **eager**: it runs its body for every item immediately,
for the side effects. (`doall` forces a lazy sequence too.)

```clojure
(doseq [x [1 2 3]]
  (println "item" x))
```

## Steps

1. Run `(announce-all [1 2 3])` as it is and see what gets printed.
2. Replace `map` with `doseq`.
3. `doseq` takes a vector with a name and the collection, then the body: `(println item)`.
