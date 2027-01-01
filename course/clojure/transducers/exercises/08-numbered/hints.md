**Tools:** `into`, `map-indexed`, `inc`, `fn`.

```clojure
(into [] (map-indexed (fn [i x] [i x])) [:a :b])      ; => [[0 :a] [1 :b]]
(into {} (map (fn [x] [x (inc x)])) [1 2])            ; => {1 2, 2 3}
```

## Steps

1. The function gets the position `i` (from 0) and the item `x`: `(fn [i x] [(inc i) x])`.
2. `(into {} (map-indexed that-function) xs)`.
