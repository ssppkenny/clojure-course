**Tools:** `(a/mult in)` makes the mult. `(a/tap m ch)` adds a channel.
`(repeatedly n f)` calls `f` n times, and `vec` makes the result a vector.

```clojure
;; a similar function: make a fresh channel and register it somewhere
(defn new-registered [registry]
  (let [c (chan 10)]
    (swap! registry conj c)
    c))
```

## Steps

1. Make the mult once, before creating the outputs.
2. Write a function that makes a channel with `(chan 10)` and taps the mult with it.
3. The function must **return the channel**, not the result of `tap`.
4. Call it `n` times with `repeatedly` and wrap the result in `vec`.
