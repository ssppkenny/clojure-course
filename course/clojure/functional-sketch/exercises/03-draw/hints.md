**Tools:** `mapv`, `into`, destructuring `{:keys [x y hue]}`.

```clojure
(into [:a] [:b :c])        ; => [:a :b :c]
```

## Steps

1. `draw-shapes`: `(mapv (fn [{:keys [x y hue]}] {:op :circle :x x :y y :r 5 :hue hue}) shapes)`.
2. `draw`: `(into [{:op :background :hue 240}] (draw-shapes state))`.
