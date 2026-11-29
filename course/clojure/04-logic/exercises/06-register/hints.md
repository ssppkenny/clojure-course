**Tools:** `throw` throws an exception value, and `ex-info` makes one from a message and a map. `try` with `catch`
handles it. For `ex-info` the type to catch is `clojure.lang.ExceptionInfo`, and `ex-message` gets the message.

```clojure
(try
  (throw (ex-info "oops" {:n 1}))
  (catch clojure.lang.ExceptionInfo e
    (ex-message e)))                  ; => "oops"
```

## Steps

1. In `register`, use `when-not` (or `if`) on `(:email user)`. When it is falsy, `throw` the `ex-info`.
2. Otherwise the last expression of `register` is `:registered`.
3. In `try-register`, wrap `(register user)` in a `try`.
4. Add a `catch clojure.lang.ExceptionInfo e` that returns `(ex-message e)`.
