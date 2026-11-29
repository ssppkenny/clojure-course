**Tools:** `seq` turns a collection into a sequence, or `nil` if it is empty, so
`(seq s)` is truthy exactly when there is something left. `rest` drops the first
item. Don't test `(first s)` for `nil`: a collection may contain `nil`s.

```clojure
(loop [n 0 s (seq [:a :b])]
  (if (seq s)
    (recur (inc n) (rest s))
    n))                       ; => 2
```

## Steps

1. Define `my-count` with one parameter, `col`.
2. Open a `loop` with `n` as `0` and `s` as `(seq col)`.
3. If `(seq s)` is truthy, `recur` with `(inc n)` and `(rest s)`.
4. Otherwise the answer is `n`.
