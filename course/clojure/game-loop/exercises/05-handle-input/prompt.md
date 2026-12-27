Write `handle-input`. It takes a game **state** (see `initial`) and an **input** (a keyword) and returns the state with the paddle moved.

- `:left` moves the paddle one column to the left (`(:x paddle)` is 1 smaller), `:right` one column to the right (1 bigger).
- The paddle must stay inside the field: its `:x` is never below `0` and never above `width - w` (so that its right end is in the last column). If the move would take it out, the paddle stays where it is.
- Any other input leaves the state as it is.

The examples show the `:paddle` of the result (it is a map with the keys `:x` and `:w`):

```clojure example
(:paddle (handle-input initial :left))
; => {:x 5, :w 4}

(:paddle (handle-input initial :right))
; => {:x 6, :w 4}

(:paddle (handle-input (assoc initial :paddle {:x 0 :w 4}) :left))
; => {:x 0, :w 4}

(= initial (handle-input initial :jump))
; => true
```
