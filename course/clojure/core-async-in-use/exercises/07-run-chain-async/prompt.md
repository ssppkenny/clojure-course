Write `(run-chain-async chain ctx)`. It is the runner from exercise 5 (`:enter` going down, `:leave` going back up in reverse), with one addition: **if a step returns a channel, wait for the context to come out of that channel**, and continue with it. If the step returns a map, use it as it is.

The function returns a **channel** that will deliver the final context. Use a `go` block. `chan?` is already defined: it tells a channel from a map. The important point is that the interceptors themselves stay simple: only the few that need to wait return a channel, and this runner is the **one place** that knows about waiting.

`note` and `later` are defined for the checks: `(note k)` is a step function that adds `k` to `:trace` at once, and `(later k)` does the same after 30 ms, through a channel.

```clojure example
(a/<!! (run-chain-async [{:enter (note :a)} {:enter (later :b)}] {:trace []}))
; => {:trace [:a :b]}
```
