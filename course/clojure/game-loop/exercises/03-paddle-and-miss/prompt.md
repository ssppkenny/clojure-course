Write two functions. Both take a game **state** (see `initial`) and return a state. The paddle is on the **last row**, row `height - 1`. It covers the columns from `(:x paddle)` for `(:w paddle)` cells: with `{:x 6 :w 4}` that is the columns 6, 7, 8 and 9.

**`bounce-paddle`**: if all three of these are true: the ball is on the last row **or lower** (`:y` at least `height - 1`), the ball is going down (`:dy` is positive), and the ball's `:x` is one of the columns of the paddle, then the ball bounces: put it on the row above the paddle (`:y` becomes `height - 2`), set `:dy` to `-1`, and add 1 to `:score`.
Otherwise return the state as it is.

**`check-miss`**: if the ball is on the last row or lower and it is still going down (`:dy` positive), the player has missed: set `:running?` to `false`. Otherwise return the state as it is.

```clojure example
(select-keys (bounce-paddle (assoc initial :ball {:x 7 :y 5 :dx 1 :dy 1})) [:ball :score])
; => {:ball {:x 7, :y 4, :dx 1, :dy -1}, :score 1}

(select-keys (bounce-paddle (assoc initial :ball {:x 2 :y 5 :dx 1 :dy 1})) [:ball :score])
; => {:ball {:x 2, :y 5, :dx 1, :dy 1}, :score 0}

(:running? (check-miss (assoc initial :ball {:x 2 :y 5 :dx 1 :dy 1})))
; => false

(:running? (check-miss (assoc initial :ball {:x 2 :y 3 :dx 1 :dy 1})))
; => true
```
