**Tools:** inside `defrecord`, after the fields, write `Comparable` and then `(compareTo [this other] ...)`. The fields of
`this` are available by name, and the other's with keywords. Vectors compare item by item, so comparing
`[major minor patch]` vectors does all the work. Once records are comparable, `sort` and `compare` use your method.

```clojure
(compare [1 10 0] [1 9 3])    ; => 1
```

## Steps

1. Add `Comparable` and `(compareTo [this other] (compare [major minor patch] [(:major other) (:minor other) (:patch other)]))`.
2. `latest` is `(last (sort versions))`.
