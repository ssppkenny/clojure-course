**Tools:** `(partial f a)` returns a new function that calls `f` with `a` first, followed by whatever arguments it gets.

```clojure
(def triple (partial * 3))
(triple 5)    ; => 15
```

## Steps

1. `add-ten` is `def` of `(partial + 10)`.
2. `short?` is `def` of `(partial shorter-than 5)`.
3. The text argument is then supplied when you call `short?`.
