**Tools:** `go-loop`, `<!`, `>!`, `close!` and `(timeout ms)`.

```clojure
;; a similar stage: pass values on, then wait one second
(defn slowly [in]
  (let [out (chan)]
    (go-loop []
      (if-some [v (<! in)]
        (do (>! out v)
            (<! (timeout 1000))
            (recur))
        (close! out)))
    out))
```

## Steps

1. Make `out` and keep it as the last expression, so the caller gets it at once.
2. Start a `go-loop` that takes from `in`.
3. For each value: put it on `out`, then wait with `(<! (timeout ms))`, then `recur`.
4. When `in` is closed, close `out`.
