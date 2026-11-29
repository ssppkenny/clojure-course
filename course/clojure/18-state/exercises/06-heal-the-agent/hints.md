**Tools:** `(agent-error a)` is the exception that made the agent fail, or `nil` if it is fine.
`(restart-agent a new-value :clear-actions true)` brings a failed agent back with a new value.

```clojure
(def a (agent 1))
(send a (fn [_] (throw (Exception. "boom"))))
;; ... later:
(when (agent-error a) (restart-agent a 0 :clear-actions true))
```

## Steps

1. Define `heal!` with two parameters: `a` and `new-value`.
2. Use `when` with `(agent-error a)` as the condition.
3. The body is `(restart-agent a new-value :clear-actions true)`.
