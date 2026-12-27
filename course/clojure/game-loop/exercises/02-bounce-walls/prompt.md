Write `bounce-walls`. It takes a game **state** (the same map as before, see `initial`) and returns the state with the ball turned back if it has gone through a wall.

The field has the columns `0` to `width - 1`, and the rows from `0` (the top) going down. Look at the ball's `:x` and `:y`:

- `:x` below `0`: set `:x` to `0` and reverse `:dx` (`1` becomes `-1`, `-1` becomes `1`).
- `:x` equal to `width` or more: set `:x` to `width - 1` and reverse `:dx`.
- `:y` below `0`: set `:y` to `0` and reverse `:dy`.
- a ball that is inside the field is not changed. The bottom is not a wall: it is where the paddle is.

The `:x` rules and the `:y` rule are independent: a ball in a corner turns both ways. The other keys of the state do not change. The examples show only the `:ball`:

```clojure example
(:ball (bounce-walls (assoc initial :ball {:x -1 :y 2 :dx -1 :dy 1})))
; => {:x 0, :y 2, :dx 1, :dy 1}

(:ball (bounce-walls (assoc initial :ball {:x 10 :y 2 :dx 1 :dy 1})))
; => {:x 9, :y 2, :dx -1, :dy 1}

(:ball (bounce-walls (assoc initial :ball {:x 5 :y -1 :dx 1 :dy -1})))
; => {:x 5, :y 0, :dx 1, :dy 1}

(:ball (bounce-walls initial))
; => {:x 5, :y 2, :dx 1, :dy 1}
```
