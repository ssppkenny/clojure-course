**Tools:** `(java.util.Collections/sort list comparator)` sorts a Java list in place. Every Clojure function is a
`java.util.Comparator`: one that takes two items and returns a negative number, zero or a positive number. `compare`
returns exactly that.

```clojure
(compare 1 2)     ; => -1
```

## Steps

1. Call `(java.util.Collections/sort names (fn [a b] (compare (count a) (count b))))`.
2. Return `names` after the sort.
