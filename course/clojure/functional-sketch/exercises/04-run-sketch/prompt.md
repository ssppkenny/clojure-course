Write `run-sketch`. It takes a **sketch** and a number of frames `n`, and returns a **vector of `n` drawings**.

A sketch is a map with three functions: `{:setup f :update f :draw f}`. `:setup` is called with no arguments and returns the first state. `:update` takes a state and returns the next state. `:draw` takes a state and returns a drawing (any value).
The result has the drawing of each state in turn: the first item is `draw` of the state that `setup` made, the second is `draw` of the state after one `update`, the third after two `update`s, and so on. With `n` of 0, the result is `[]`.
(Inside your function, `update` is the name of the function you took out of the map, not Clojure's own `update`.)

A tiny sketch counts: the state is a number, `inc` is the update, and drawing turns the number into a string:

```clojure example
(run-sketch {:setup (fn [] 0) :update inc :draw str} 4)
; => ["0" "1" "2" "3"]

(run-sketch {:setup (fn [] 0) :update inc :draw str} 0)
; => []

(run-sketch {:setup setup :update update-state :draw :frame} 3)
; => [0 1 2]
```
