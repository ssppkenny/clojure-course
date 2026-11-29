**Tools:** `(agent value)` makes an agent. `(send a f arg ...)` queues `(f old-value arg ...)` to run **once**, later, on
another thread, and returns at once. `(await a)` waits until the queued updates are done. The update function may have side
effects: it is not retried.

```clojure
(def log (agent []))
(send log conj :started)
(await log)
@log                 ; => [:started]
```

## Steps

1. `ledger` is `(def ledger (agent {}))`.
2. In `add-entry`, call `(send ledger (fn [m] ...))`.
3. Inside the function, first `(record! [:add entry-name])`, then return `(assoc m entry-name amount)`.
