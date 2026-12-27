Write `scale-fns`. It is a **map**: each key is a mode (a keyword), and each value is a **function** that decides how big a tile is. All three functions take the same three arguments and return a number (a double):

1. `t`, the time (a number);
2. `tile`, a map with the centre of the tile in `:cx` and `:cy`;
3. `mouse`, a vector `[mx my]` with the position of the mouse.

The three modes:

- `:static` always returns `1.0`, whatever the arguments.
- `:horizontal` returns `(wave t phase)` where `phase` is the distance between the tile and the mouse **along x only**: `|cx − mx|` divided by `10.0`. (`Math/abs` gives the absolute value.)
- `:radial` returns `(wave t phase)` where `phase` is the straight-line distance between the centre of the tile and the mouse, divided by `10.0`. (The distance is `(Math/sqrt (+ (* dx dx) (* dy dy)))`, with `dx = cx − mx` and `dy = cy − my`.)

`wave` is defined. To call a function from the map: `((:horizontal scale-fns) t tile mouse)`.

```clojure example
((:static scale-fns) 3.0 {:cx 15.0 :cy 5.0} [5.0 0.0])
; => 1.0

((:horizontal scale-fns) 0.0 {:cx 15.0 :cy 5.0} [5.0 0.0])
; => 0.5792645075960517

((:radial scale-fns) 0.0 {:cx 15.0 :cy 5.0} [5.0 0.0])
; => 0.5503789266981074

(vec (sort (keys scale-fns)))
; => [:horizontal :radial :static]
```
