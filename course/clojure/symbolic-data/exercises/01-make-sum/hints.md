**Tools:** `cond`, `number?`, `=` and `list`. The symbol `+` is written `'+`.

```clojure
(list '+ 'x 2)    ; => (+ x 2)
```

## Steps

1. The first case: both `(number? a)` and `(number? b)`.
2. Then `a` is 0, then `b` is 0.
3. The last case: `(list (quote +) a b)`, or `(list '+ a b)`.
