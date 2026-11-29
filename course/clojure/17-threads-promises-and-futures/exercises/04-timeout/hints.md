**Tools:** `(deref ref timeout-ms timeout-value)` waits at most `timeout-ms` milliseconds and returns `timeout-value` if
there is no value by then.

```clojure
(deref (promise) 100 :nothing)    ; => :nothing, after 100 ms
```

## Steps

1. Define `wait-for` with two parameters, `p` and `ms`.
2. Call `(deref p ms :gave-up)`.
