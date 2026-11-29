**Tools:** `go` starts a process. `(<! in)` is an expression whose value is
whatever was taken. `(>! out v)` puts `v`.

```clojure
;; a similar process: take a name, put a greeting
(defn greeter [in out]
  (go (let [name (<! in)]
        (>! out (str "Hello " name)))))
```

## Steps

1. Waiting is needed, so the body goes inside `go`.
2. Take the number from `in`.
3. Compute with it as with any value.
4. Put the result on `out`.
