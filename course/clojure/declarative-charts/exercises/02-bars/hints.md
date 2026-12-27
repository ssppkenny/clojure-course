**Tools:** destructuring `{:keys [y width height]}`, `apply max`, `map`, `map-indexed`, `linear`, `vec`.

```clojure
(apply max (map :v [{:v 3} {:v 9}]))          ; => 9
(map-indexed (fn [i x] [i x]) [:a :b])        ; => ([0 :a] [1 :b])
```

## Steps

1. If `data` is empty, return `[]`.
2. `slot` is `(/ width (double (count data)))`; `scale` is `(linear [0 (apply max (map y data))] [0 height])`.
3. With `map-indexed`, for the row number `i` and the `row`: `h` is `(scale (y row))`.
4. The rect: `[:rect {:x (+ (* i slot) (* slot 0.1)) :y (- height h) :width (* slot 0.8) :height h}]`.
