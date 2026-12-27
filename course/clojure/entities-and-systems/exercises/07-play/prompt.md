`tick` is defined. Write `play`. It takes a starting **world** and a sequence of **frames**, and returns the final world. A **frame** is the **set** of the keys held down in that moment, for example `#{:left}`, `#{:fire}` or `#{}`.

For each frame, in order: put the set in the world under `:pressed`, and then call `tick` with `dt` equal to `1`. The world that comes out is the start of the next frame.

```clojure example
(:player (play world0 [#{:left} #{:left} #{}]))
; => {:x 6, :y 9, :w 1, :h 1}

(:bullets (play world0 [#{:fire}]))
; => [{:x 10, :y 5, :w 1, :h 1}]

(select-keys (play (assoc world0 :enemies [{:x 8 :y 1 :w 1 :h 1}]) [#{:left} #{:fire} #{} #{}])
             [:score :bullets :enemies])
; => {:score 10, :bullets [], :enemies []}
```
