**Tools:** `filter`, `map`, `key`, `sort`, `vec`, `(fn [[k v]] ...)`.

```clojure
(filter (fn [[k v]] (< v 5)) {:a 1 :b 9})   ; => ([:a 1])     pairs that pass
(map key [[:a 1] [:b 9]])                   ; => (:a :b)       the key of each pair
(vec (sort [:b :a]))                        ; => [:a :b]
```

## Steps

1. Keep the entries whose count is below the limit: `(filter (fn [[k v]] (< v limit)) inv)`.
2. Take the key of each remaining entry with `(map key ...)`.
3. `sort` them and turn the result into a vector with `vec`. A `->>` chain reads well here.
