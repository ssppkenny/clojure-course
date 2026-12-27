**Tools:** `swap!` with a function and an extra argument, `when`, `=`, `first`, `second`.

```clojure
(def a (atom 1))
(swap! a (fn [state event] (+ state event)) 10)      ; the function gets the state and the extra argument
```

## Steps

1. `(swap! app ui-update event)`.
2. `(when (= :load (first event)) ...)`.
3. Inside: `(swap! app ui-update [:loaded (invoke :load-track {:name (second event)})])`.
4. End with `nil`.
