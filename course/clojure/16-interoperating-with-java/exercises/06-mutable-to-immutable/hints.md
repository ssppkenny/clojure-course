**Tools:** `(java.util.ArrayList.)` makes a new, empty, **mutable** list. `(.add list item)` adds in place. `doseq` runs a
body for each item. `vec` turns a Java collection into an immutable Clojure vector.

```clojure
(let [l (java.util.ArrayList.)]
  (.add l :a)
  (.add l :b)
  (vec l))             ; => [:a :b]
```

## Steps

1. Define `collect-items` with one parameter, `items`.
2. In a `let`, make the list: `result (java.util.ArrayList.)`.
3. Use `doseq` to `.add` each item, then return `(vec result)`.
