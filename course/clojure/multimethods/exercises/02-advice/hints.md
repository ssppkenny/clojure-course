**Tools:** the dispatch function gets the same arguments as the multimethod and can compute anything. `cond` picks the first
test that is true.

```clojure
(defmulti label (fn [n] (if (even? n) :even :odd)))
```

## Steps

1. Replace `(fn [temp] nil)` with a function that uses `cond`.
2. Test `(< temp 0)` first, then `(< temp 20)`, and use `:else` for the last case.
