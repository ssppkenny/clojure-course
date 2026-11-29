**Tools:** `*print-length*` is a dynamic var that limits how many items of a
collection the printer shows. `binding` sets it temporarily. `pr-str` returns the
printed form of a value as a string.

```clojure
(binding [*print-length* 1]
  (pr-str [:a :b :c]))        ; => "[:a ...]"
```

## Steps

1. Define `short-print` with one parameter.
2. Open a `binding` that sets `*print-length*` to `2`.
3. In its body, call `pr-str` on the collection.
