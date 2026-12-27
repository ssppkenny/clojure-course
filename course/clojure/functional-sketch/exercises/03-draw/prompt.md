A **drawing** is a vector of **commands**, and a command is a map with an `:op` (what to draw) and the details. Write two functions.

**`draw-shapes`** takes a state (a map with `:shapes`) and returns a vector with one command for each shape, in the same order. The command is a map with five keys: `{:op :circle :x x :y y :r 5 :hue hue}`, where `x`, `y` and `hue` are those of the shape and the radius `:r` is always `5`.

**`draw`** takes a state and returns a vector whose first item is the background command `{:op :background :hue 240}`, followed by all the commands of `draw-shapes`. The first command is drawn first, so it is at the back.

```clojure example
(draw-shapes {:frame 0 :shapes [{:x 10 :y 20 :dx 1 :dy 1 :hue 30}]})
; => [{:op :circle, :x 10, :y 20, :r 5, :hue 30}]

(draw (setup))
; => [{:op :background, :hue 240}
;     {:op :circle, :x 10, :y 10, :r 5, :hue 0}
;     {:op :circle, :x 90, :y 50, :r 5, :hue 120}]
```
