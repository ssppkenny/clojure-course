**Tools:** `(io! body...)` runs the body, but throws an `IllegalStateException` when it runs inside a transaction. A
`send` inside `dosync` is held until the transaction commits, and dropped if it doesn't.

```clojure
(dosync (io! (println "hi")))   ; throws IllegalStateException
```

## Steps

1. In `charge-card!`, put the `swap!` inside `(io! ...)`.
2. In `sell!`, write `(dosync (alter stock - qty) (send receipts conj qty))`.
