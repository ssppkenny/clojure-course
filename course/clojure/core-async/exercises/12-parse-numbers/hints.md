**Tools:** `(a/pipeline-blocking 4 out xf in)`, `(keep f)` as the transducer,
`(a/to-chan! items)` for the input and `(a/into [] out)` to collect.

```clojure
(into [] (keep #(when (even? %) (* % 10))) [1 2 3 4])   ; => [20 40]
```

## Steps

1. Make an output channel `out` with a buffer, for example `(chan 8)`.
2. Call `a/pipeline-blocking` with 4, `out`, `(keep slow-parse)` and `(a/to-chan! strings)`.
3. `keep` drops the `nil` results for strings that do not parse.
4. As the last expression, collect `out` with `a/into`.
