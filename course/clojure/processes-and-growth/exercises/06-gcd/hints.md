**Tools:** `mod`, `zero?` and `recur`.

```clojure
(mod 206 40)    ; => 6
```

## Steps

1. If `b` is zero, the answer is `a`.
2. Otherwise `recur` with `b` and `(mod a b)`.
