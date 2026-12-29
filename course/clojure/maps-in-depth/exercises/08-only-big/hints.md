**Tools:** `filter`, `into`, `(fn [[k v]] ...)`. (Alternative: `reduce-kv`.)

```clojure
(filter (fn [[k v]] (> v 1)) {:a 1 :b 2})            ; => ([:b 2])
(into {} [[:b 2]])                                   ; => {:b 2}
(into {} (filter (fn [[k v]] (> v 1))) {:a 1 :b 2})  ; => {:b 2}   the same in one call: filter as a "transducer"
(reduce-kv (fn [m k v] (if (> v 1) (assoc m k v) m)) {} {:a 1 :b 2})   ; => {:b 2}
```

## Steps

1. Write the test on one entry: `(fn [[k v]] (>= v n))`.
2. Filter `inv` with it: you get pairs.
3. Pour the pairs into `{}`: `(into {} (filter test) inv)` or `(into {} (filter test inv))`.
