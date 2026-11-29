**Tools:** `(seq coll)` is `nil` for an empty collection and truthy otherwise.
`when` returns its body if the condition is truthy and `nil` if not.

```clojure
(when (seq [1]) :has-items)   ; => :has-items
(when (seq []) :has-items)    ; => nil
```

## Steps

1. Define `non-empty` with one parameter.
2. Use `when` with `(seq coll)` as the condition.
3. The body is `coll` itself (not the seq).
