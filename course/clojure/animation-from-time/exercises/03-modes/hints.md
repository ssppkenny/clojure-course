**Tools:** a map of `fn`s, destructuring in the arguments `{:keys [cx cy]}` and `[mx my]`, `Math/abs`, `Math/sqrt`.

```clojure
(def ops {:add (fn [a b] (+ a b)) :mul (fn [a b] (* a b))})
((ops :mul) 3 4)                              ; => 12
(Math/sqrt (+ (* 3 3) (* 4 4)))               ; => 5.0
```

## Steps

1. `{:static (fn [t tile mouse] 1.0) ...}` is the first entry.
2. `:horizontal`: `(fn [t {:keys [cx]} [mx _]] (wave t (/ (Math/abs (- cx mx)) 10.0)))`.
3. `:radial`: compute `dx` and `dy` with `let`, then the distance with `Math/sqrt`.
