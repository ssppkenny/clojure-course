**Tools:** `and`, `<`, `+`, `:x` and the other keywords as functions.

```clojure
(< 0 (+ 1 1))             ; => true
(and (< 1 2) (< 3 2))     ; => false
```

## Steps

1. In x: `a` starts before `b` ends `(< (:x a) (+ (:x b) (:w b)))`, and `b` starts before `a` ends.
2. The same two tests for y.
3. Join all four with `and`.
