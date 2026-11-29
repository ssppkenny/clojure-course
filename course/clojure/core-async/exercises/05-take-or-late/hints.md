**Tools:** `alts!` works inside `go`. A `go` block returns a channel that
delivers the value of its last expression.

```clojure
;; which of two channels answers first?
(defn first-of [a b]
  (go (let [[v port] (alts! [a b])]
        (if (= port a) [:from-a v] [:from-b v]))))
```

## Steps

1. Return a `go` block instead of `(chan)`.
2. Inside it, wait on `ch` and on `(timeout ms)`.
3. Compare `port` with `ch`.
4. Make the last expression either the value or `:late`.
