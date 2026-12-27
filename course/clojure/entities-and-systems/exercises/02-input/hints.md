**Tools:** destructuring `{:keys [pressed width player]}`, `contains?` on a set, `max`, `min`, `assoc-in`.

```clojure
(contains? #{:a :b} :a)           ; => true
(assoc-in {:player {:x 1}} [:player :x] 7)      ; => {:player {:x 7}}
```

## Steps

1. `dx` is `(+ (if (contains? pressed :left) -1 0) (if (contains? pressed :right) 1 0))`.
2. The wanted `x` is `(+ (:x player) (* dx player-speed dt))`.
3. Keep it with `(max 0 (min (- width (:w player)) wanted))`.
4. `(assoc-in world [:player :x] x)`.
