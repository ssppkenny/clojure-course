Write `move-ball`. It takes a game **state** (a map) and returns the state with the ball moved one step. Nothing else changes.

The state is a map. `initial` is this one:

```clojure
{:width 10 :height 6                  ; the size of the field, in cells
 :ball {:x 5 :y 2 :dx 1 :dy 1}        ; where the ball is, and how far it moves in one step
 :paddle {:x 6 :w 4}                  ; the paddle: its left column and its width
 :score 0 :running? true}
```

The new `:ball` has `:x` equal to the old `:x` plus `:dx`, and `:y` equal to the old `:y` plus `:dy`. `:dx` and `:dy` stay as they were, and so do all the other keys of the state.

```clojure example
(move-ball initial)
; => {:width 10,
;     :height 6,
;     :ball {:x 6, :y 3, :dx 1, :dy 1},
;     :paddle {:x 6, :w 4},
;     :score 0,
;     :running? true}

(:ball (move-ball {:width 10 :height 6 :ball {:x 3 :y 4 :dx -1 :dy -1}}))
; => {:x 2, :y 3, :dx -1, :dy -1}
```
