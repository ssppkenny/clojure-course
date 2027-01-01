**Tools:** `transduce`, `comp`, `filter`, `map`, `+`.

```clojure
(transduce (map inc) + [1 2 3])                         ; => 9
(transduce (comp (filter odd?) (map inc)) + [1 2 3])    ; => 6      1 and 3 kept, then 2 + 4
(filter :paid? [{:paid? true}])                         ; a keyword works as the test
```

## Steps

1. The first step keeps the paid orders: `(filter :paid?)`.
2. The second step takes the total of each: `(map :total)`.
3. `(transduce (comp step1 step2) + orders)`.
