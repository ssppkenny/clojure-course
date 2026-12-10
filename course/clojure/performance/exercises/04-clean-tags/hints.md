**Tools:** `(into #{} xf coll)` runs the items through the transducer `xf` and puts the results in a set.
`clojure.string/trim`, `clojure.string/lower-case` and `clojure.string/blank?` do the cleaning. `(remove pred)` is a
transducer too.

```clojure
(into #{} (map inc) [1 1 2])    ; => #{2 3}
```

## Steps

1. Build the transducer with `comp`: `(map clojure.string/trim)`, `(remove clojure.string/blank?)`, `(map clojure.string/lower-case)`.
2. Pass it to `(into #{} ... tags)`.
