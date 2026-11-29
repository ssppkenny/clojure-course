**Tools:** `a/thread`, `a/<!!`, `loop`/`recur`, `a/merge`, `a/into`.
`(into [] cat vectors)` joins a collection of vectors into one.

```clojure
;; a similar worker: count the jobs it handled
(a/thread (loop [n 0]
            (if-some [x (a/<!! jobs)]
              (recur (inc n))
              n)))
```

## Steps

1. Put the items on a jobs channel with `a/to-chan!`.
2. Start `n` workers with `mapv` over `(range n)`. Each is a `thread` that loops: take a job, call `f`, add the result to a vector, stop with that vector when `jobs` is closed.
3. Merge the `n` worker channels with `a/merge`, and collect them with `a/into []`. That gives a vector of vectors.
4. In a `go` block, join them with `(into [] cat ...)` and return that.
