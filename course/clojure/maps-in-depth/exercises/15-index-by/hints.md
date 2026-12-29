**Tools:** `zipmap`, `map`.

```clojure
(map :id [{:id 1} {:id 2}])                   ; => (1 2)
(zipmap [1 2] [{:id 1} {:id 2}])              ; => {1 {:id 1}, 2 {:id 2}}
(zipmap [:a :a] [1 2])                        ; => {:a 2}     the same key twice: the last wins
```

## Steps

1. The keys: `(map f items)`.
2. The values: `items`.
3. `(zipmap keys values)`.
