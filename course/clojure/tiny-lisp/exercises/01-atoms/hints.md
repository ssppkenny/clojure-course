**Tools:** `cond`, `symbol?`, `contains?`, `throw` with `ex-info`, and `str`.

```clojure
(contains? {'x 1} 'x)    ; => true
(throw (ex-info "message" {}))
```

## Steps

1. Test `(symbol? expr)` first.
2. If the environment contains it, return `(env expr)`; otherwise throw `(ex-info (str "Unbound symbol: " expr) {})`.
3. The last case, `:else`, returns `expr`.
