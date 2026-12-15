**Tools:** `(symbol? a)` tells whether the optional name is there. `(when (:name f) {(:name f) f})` is a map with the binding, or
`nil`, which `merge` ignores.

```clojure
(merge {:a 1} nil {:b 2})    ; => {:a 1, :b 2}
```

## Steps

1. In the `fn` clause, destructure `[a b c] more`. If `(symbol? a)`, the closure is `{:name a :params b :body c :env env}`; else `{:params a :body b :env env}`.
2. In `apply-fn`, merge the saved environment, then `(when (:name f) {(:name f) f})`, then the parameters.
