**Tools:** `defmethod`, `linear`, `map-indexed`, `str`, `clojure.string/join`, `max`.

```clojure
(clojure.string/join " " ["a" "b" "c"])      ; => "a b c"
(str (* 2 50.0) "," 25.0)                    ; => "100.0,25.0"
```

## Steps

1. `n` is `(count data)`; `step` is `(/ width (double (max 1 (dec n))))`.
2. `scale` is `(linear [0 (apply max (map y data))] [height 0])`.
3. `points` is `(map-indexed (fn [i row] (str (* i step) "," (scale (y row)))) data)`.
4. `(clojure.string/join " " points)` makes the string; put it in the polyline.
