Write `play`. It takes a starting **state** (a map) and a **vector of frames**, and returns the state after the last frame. A **frame** is a vector of inputs (`:left` or `:right`), and it may be empty: it says what the player pressed during that moment.

For each frame, in order: first apply every input of the frame, one after the other, with `handle-input` (the state goes in, the state comes out); then call `step` once. The state that comes out of a frame is the start of the next frame.
`step` and `handle-input` are defined.

```clojure example
(select-keys (play initial [[] [] []]) [:ball :score :running?])
; => {:ball {:x 8, :y 4, :dx 1, :dy -1}, :score 1, :running? true}

(:paddle (play (assoc initial :paddle {:x 2 :w 4}) [[:right] [:right :right] []]))
; => {:x 5, :w 4}

(= initial (play initial []))
; => true
```
