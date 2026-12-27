**Tools:** `add-watch`, `deref` or `@`, `let`, `fn`.

```clojure
(def a (atom 1))
(add-watch a :w (fn [key ref old new] (println "now" new)))
(swap! a inc)        ; prints: now 2
```

## Steps

1. A local function `draw` that takes a value and calls `render!` as described.
2. `(add-watch state :mount (fn [_ _ _ new-value] (draw new-value)))`.
3. `(draw @state)` for the first picture, and `nil` at the end.
