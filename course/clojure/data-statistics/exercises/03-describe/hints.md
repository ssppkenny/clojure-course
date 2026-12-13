**Tools:** `fuse` takes a map of statistics and runs them all in one `transduce`.

```clojure
(transduce identity (fuse {:lo k/min :hi k/max}) [3 1 2])    ; => {:lo 1.0, :hi 3.0}
```

## Steps

1. Call `transduce` once, with `(fuse {...})` as the statistic.
2. The four entries are `k/min`, `k/max`, `k/mean` and `k/standard-deviation-p`.
