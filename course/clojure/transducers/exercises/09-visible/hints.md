**Tools:** `into`, `comp`, `filter`, `map`, `name`, `pos?`, `(fn [[k n]] ...)`.

```clojure
(into {} (map (fn [[k n]] [(name k) n])) {:a 1})                        ; => {"a" 1}
(into {} (comp (filter (fn [[k n]] (pos? n))) (map (fn [[k n]] [k (inc n)]))) {:a 1 :b 0})   ; => {:a 2}
```

## Steps

1. First step: `(filter (fn [[_ n]] (pos? n)))`.
2. Second step: `(map (fn [[k n]] [(name k) n]))`.
3. `(into {} (comp step1 step2) stock)`.
