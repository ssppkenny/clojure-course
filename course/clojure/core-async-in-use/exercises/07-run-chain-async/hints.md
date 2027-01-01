**Tools:** `go`, `loop`/`recur` inside `go`, `<!`, `chan?`, `keep`, `concat`, `reverse`.

```clojure
(concat (keep :enter chain) (keep :leave (reverse chain)))
; every function to run, in order: all the enters, then all the leaves reversed
```

## Steps

1. Build the list of functions to run: the `:enter` functions in order, then the `:leave` functions of `(reverse chain)`. `keep` drops the missing ones.
2. Start a `go` block with a `loop` over that list and the context.
3. Call the first function on the context. If the result is a channel (`chan?`), take from it with `<!`. Then `recur` with the rest and the new context.
4. When the list is empty, the value of the loop (the context) is what the `go` block delivers.
