**Tools:** a request is an ordinary map. `{:keys [a reply]}` in a `let` picks
out `:a` and `:reply`.

```clojure
;; a similar server: answer with a greeting
(defn greet-server [requests]
  (go (let [{:keys [name reply]} (<! requests)]
        (>! reply (str "Hello " name)))))
```

## Steps

1. Start a `go` block.
2. Take the request and pick out `n` and `reply`.
3. Compute the square.
4. Put it on `reply`, not on `requests`.
