Write `states`. It takes an **initial state** (a map) and a **collection of events** (a vector of event vectors) and returns a **vector of states**.
The first item of the result is the initial state itself, and then comes one state for each event: the state after that event. Each state is made from the one before it, with `update-state`.

So the result has one more item than there are events. With no events, it holds only the initial state.

```clojure example
(states {:temp 18 :target 20 :heating? false} [[:tick] [:tick] [:set-target 18]])
; => [{:temp 18, :target 20, :heating? false}
;     {:temp 19, :target 20, :heating? true}
;     {:temp 20, :target 20, :heating? true}
;     {:temp 20, :target 18, :heating? true}]

(states {:temp 18 :target 20 :heating? false} [])
; => [{:temp 18, :target 20, :heating? false}]
```
