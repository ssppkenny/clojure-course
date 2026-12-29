**Tools:** `reduce`, `update`, `fnil`, `inc`.

```clojure
(update {} "x" (fnil inc 0))                    ; => {"x" 1}
(update {"x" 1} "x" (fnil inc 0))               ; => {"x" 2}
(reduce (fn [total n] (+ total n)) 0 [1 2 3])   ; => 6      (reduce f start items)
```

## Steps

1. Start from `{}`: `(reduce f {} items)`.
2. `f` takes the map so far and one item: `(fn [counts item] ...)`.
3. It returns the map with the count of that item raised by one: `(update counts item (fnil inc 0))`.
