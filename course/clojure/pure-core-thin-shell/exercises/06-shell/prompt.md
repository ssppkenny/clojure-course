Write `start!`. It takes four things: an **initial state** (any value), an **update function** `(fn [state event] new-state)`, a **view function** `(fn [state] data)` and a **render function** `(fn [data] ...)` that draws (here: any function of one argument).
It does this:

1. puts the initial state in an **atom**;
2. draws the first view at once: it calls `render!` with `(view-fn initial-state)`;
3. adds a **watch** to the atom: every time the atom changes, it calls `render!` with the view of the new state;
4. returns a function `dispatch!`. `dispatch!` takes one argument, an **event**, changes the atom with `(swap! state update-fn event)`, and returns `nil`.

To see it work, let the "drawing" be a `conj` onto an atom called `log`. The state is a number, the event is a number to add, and the view turns the state into a string:

```clojure example
(let [log (atom [])
      dispatch! (start! 0 + str #(swap! log conj %))]
  (dispatch! 5)
  (dispatch! 2)
  @log)
; => ["0" "5" "7"]

(let [dispatch! (start! 0 + str (fn [_] nil))]
  (dispatch! 1))
; => nil
```
