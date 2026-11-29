**Tools:** `(a/to-chan! items)` makes an input channel.
`(a/into [] out)` returns a channel that delivers all values of `out` as a
vector after it closes.

```clojure
;; the job: handle one value x, answer on result, then close result
(fn [x result]
  (go (do (>! result (<! (some-async-function x)))
          (close! result))))
```

## Steps

1. In a `let`, create `out` with `(chan 4)`.
2. Call `a/pipeline-async` with 4, `out`, the job and the input channel.
3. In the job, use `square-later` as the asynchronous function.
4. As the last expression, collect `out` with `a/into`.
