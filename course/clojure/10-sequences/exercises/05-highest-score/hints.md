**Tools:** `(reduce f init coll)` calls `(f result item)` for each item, using the return value as the next `result`.
`max` returns the larger of its arguments.

```clojure
(reduce (fn [total n] (+ total n)) 0 [1 2 3])   ; => 6
```

## Steps

1. Define `highest-score` with one parameter, `players`.
2. Write the reducing function: it takes the highest score so far, `hi`, and a `player`.
3. It returns `(max hi (:score player))`.
4. Call `reduce` with that function, `0` and `players`.
