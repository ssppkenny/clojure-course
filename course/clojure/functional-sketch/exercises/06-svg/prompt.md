This is the only place that knows about pictures: the rest of the sketch only makes commands. Write two functions.

**`element`** takes **one command** (a map) and returns a **hiccup vector**. Look at the examples for the exact shape. `H` is the `:hue` of the command, and the colour is a **string** with no spaces, made with `str`: `(str "hsl(" hue ",50%,20%)")` is `"hsl(240,50%,20%)"`.

- `:background` becomes `[:rect {:width 100 :height 100 :fill "hsl(H,50%,20%)"}]`
- `:circle` becomes `[:circle {:cx x :cy y :r r :fill "hsl(H,80%,60%)"}]` (`:cx` and `:cy` are the `:x` and `:y` of the command)
- `:line` becomes `[:line {:x1 .. :y1 .. :x2 .. :y2 .. :stroke "white"}]` (the four numbers are those of the command; a line has no hue)

**`->svg`** takes a **vector of commands** and returns `[:svg {:viewBox "0 0 100 100"} e1 e2 ...]`: the attribute map first, then the `element` of each command, in order.

```clojure example
(element {:op :background :hue 240})
; => [:rect {:width 100, :height 100, :fill "hsl(240,50%,20%)"}]

(element {:op :circle :x 10 :y 20 :r 5 :hue 120})
; => [:circle {:cx 10, :cy 20, :r 5, :fill "hsl(120,80%,60%)"}]

(element {:op :line :x1 0 :y1 0 :x2 10 :y2 10})
; => [:line {:x1 0, :y1 0, :x2 10, :y2 10, :stroke "white"}]

(->svg [{:op :background :hue 240} {:op :circle :x 10 :y 20 :r 5 :hue 120}])
; => [:svg
;     {:viewBox "0 0 100 100"}
;     [:rect {:width 100, :height 100, :fill "hsl(240,50%,20%)"}]
;     [:circle {:cx 10, :cy 20, :r 5, :fill "hsl(120,80%,60%)"}]]
```
