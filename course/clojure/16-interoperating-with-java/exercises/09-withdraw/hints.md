**Tools:** `(throw (ex-info message data-map))` throws an exception that carries data. The caller can use `ex-message` and
`ex-data` on it.

```clojure
(try (throw (ex-info "nope" {:code 7}))
     (catch clojure.lang.ExceptionInfo e (ex-data e)))   ; => {:code 7}
```

## Steps

1. Use `if` with the test `(> amount balance)`.
2. In that case `(throw (ex-info "insufficient funds" {:short-by (- amount balance)}))`.
3. Otherwise return `(- balance amount)`.
