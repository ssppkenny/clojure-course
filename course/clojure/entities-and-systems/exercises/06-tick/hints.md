**Tools:** `some`, `assoc`, `reduce` with a function of the world and a system, a vector of functions.

```clojure
(some #(> % 3) [1 5 2])                         ; => true
(reduce (fn [w f] (f w 1)) 0 [+ *])             ; => 0   (the world is the accumulator)
```

## Steps

1. `over-system`: `(if (some #(>= (+ (:y %) (:h %)) (:y player)) enemies) (assoc world :game-over? true) world)`.
2. `(def systems [input-system fire-system move-system collision-system over-system])`.
3. `tick`: `(if (:game-over? world) world (reduce (fn [w system] (system w dt)) world systems))`.
