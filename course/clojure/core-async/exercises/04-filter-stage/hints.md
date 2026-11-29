**Tools:** `go-loop`, `<!`, `>!`, `close!` and `when`.

```clojure
;; a similar stage: increment every value
(defn inc-stage [in]
  (let [out (chan 10)]
    (go-loop []
      (if-some [v (<! in)]
        (do (>! out (inc v))
            (recur))
        (close! out)))
    out))
```

## Steps

1. Keep `out` as the last expression, so the caller gets it at once.
2. Before it, start a `go-loop` that takes from `in`.
3. Put the value only `when` `(pred v)` is true, and always `recur`.
4. When `in` is finished, close `out`.
