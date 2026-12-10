**Tools:** `(try body... (finally cleanup...))` runs the cleanup whether the body finished or threw, and the value of the
`try` is the body's value. `~@body` splices the body forms into the template.

```clojure
(try (/ 1 0) (finally (println "cleaning up")))   ; prints, then throws
```

## Steps

1. The template becomes `(let [~name ~expr] (try ~@body (finally (.close ~name))))`.
2. You no longer need the `result#` name: `try` returns the body's value.
