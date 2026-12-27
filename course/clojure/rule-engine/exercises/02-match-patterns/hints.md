**Tools:** `reduce`, `for` with `:let` and `:when`, `vec`, `match-pattern` (defined).

```clojure
(vec (for [a [1 2] b [10 20] :let [s (+ a b)] :when (odd? s)] s))     ; => [11 21]
(reduce (fn [acc x] (conj acc (* x x))) [] [1 2 3])                    ; => [1 4 9]
```

## Steps

1. Start the `reduce` with `[bindings]`: a vector with one binding map. The patterns are the items that you go through.
2. For one pattern: for every binding `b` that you have so far and every fact `f`, call `(match-pattern pattern f b)`. Keep the ones that are not `nil`.
3. The result of one pattern is the vector of new bindings, and it is the starting point for the next pattern.
