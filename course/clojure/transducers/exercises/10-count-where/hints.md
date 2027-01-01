**Tools:** `transduce`, `filter`, `completing`, `inc`.

```clojure
(transduce (map inc) (completing (fn [sum x] (+ sum x))) 0 [1 2 3])   ; => 9
(fn [n _] (inc n))                  ; the reducing function: the _ is the item we ignore
```

## Steps

1. The step: `(filter pred)`.
2. The reducing function: `(completing (fn [n _] (inc n)))`.
3. `(transduce step reducing-function 0 xs)`: the starting value `0` goes before the collection.
