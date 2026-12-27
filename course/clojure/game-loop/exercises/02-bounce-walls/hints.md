**Tools:** `cond`, destructuring a vector `[x dx]`, `let` with the same name again, `-`.

```clojure
(let [[x dx] (cond (< 5 0) [0 -1] :else [5 1])] [x dx])      ; => [5 1]
```

## Steps

1. Take `x y dx dy` out of `(:ball state)`, and `width` out of the state.
2. `(let [[x dx] (cond (< x 0) [0 (- dx)] (>= x width) [(dec width) (- dx)] :else [x dx]) ...])` decides the horizontal part.
3. In the same way `[y dy]` with `(if (< y 0) [0 (- dy)] [y dy])`.
4. `(assoc state :ball {:x x :y y :dx dx :dy dy})`.
