**Tools:** `(a/thread body)` returns a channel with the value of `body`.
`(a/<!! ch)` blocks until it has a value. `mapv` is like `map` but builds a
vector right away.

```clojure
;; a similar function: start a thread per name, collect the greetings
(defn greet-all [names]
  (let [chans (mapv (fn [n] (a/thread (str "Hello " n))) names)]
    (a/thread (mapv a/<!! chans))))
```

## Steps

1. Start one `thread` per item and keep the channels in a vector, using `mapv`.
2. Each thread calls `slow-square` on its item.
3. Collect the results by taking from each channel in order with `<!!`.
4. Do the collecting inside another `thread`, and return that thread's channel.

`map` is lazy: it starts a thread only when something reads the sequence, so use `mapv` to start them all now.
