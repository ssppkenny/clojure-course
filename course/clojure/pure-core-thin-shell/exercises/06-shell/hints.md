**Tools:** `atom`, `add-watch`, `swap!`, `let`, `fn`.

```clojure
(def a (atom 0))
(add-watch a :log (fn [key ref old new] (println old "->" new)))
(swap! a + 5)       ; prints 0 -> 5
(swap! a (fn [state event] (+ state event)) 10)    ; applies (f state 10)
```

## Steps

1. `(let [state (atom init)] ...)` holds the state.
2. `(add-watch state :render (fn [_ _ _ new-state] (render! (view-fn new-state))))`.
3. Call `(render! (view-fn init))` once for the first picture.
4. Return `(fn [event] (swap! state update-fn event) nil)`.
