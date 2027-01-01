**Tools:** `chan` with three arguments, `fn`, `ex-message`.

```clojure
(chan 10 (map inc) (fn [e] {:error (ex-message e)}))
; buffer 10, a transducer, and a handler for exceptions
```

## Steps

1. Call `chan` with `n`, `xf` and a function of one argument, the exception.
2. The function returns the map `{:error (ex-message e)}`.
