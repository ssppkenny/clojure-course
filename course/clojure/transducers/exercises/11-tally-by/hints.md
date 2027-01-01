**Tools:** `transduce`, `map`, `completing`, `update`, `fnil`.

```clojure
(update {} :a (fnil inc 0))                                 ; => {:a 1}
(transduce (map inc) (completing conj) [] [1 2])            ; => [2 3]     the function can be any 2-argument function
```

## Steps

1. The step: `(map f)`.
2. The reducing function: `(completing (fn [m k] (update m k (fnil inc 0))))`.
3. `(transduce step reducing-function {} xs)`.
