**Tools:** `reduce`, `assoc`, `tick`.

```clojure
(reduce (fn [acc x] (+ acc x)) 0 (repeat 3 5))        ; => 15
```

## Steps

1. `(reduce (fn [world pressed] ...) world0 frames)`.
2. In the function: `(tick (assoc world :pressed pressed) 1)`.
