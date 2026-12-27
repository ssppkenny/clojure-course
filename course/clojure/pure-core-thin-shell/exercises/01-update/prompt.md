Write `update-state`. It takes a **state** (a map) and an **event** (a vector) and returns the **new state** (a map).

The state has three keys: `:temp` (the temperature, a number), `:target` (the temperature the user wants, a number) and `:heating?` (`true` or `false`). `initial` is `{:temp 18 :target 21 :heating? false}`.
The first item of the event says what happened:

- `[:set-target n]`: the new state is the same, but `:target` is `n`.
- `[:tick]`: one minute goes by. First work out `:heating?`: it becomes `true` when `:temp` is **below** `:target`, and `false` otherwise. Then change `:temp` by one: up by 1 if the new `:heating?` is `true`, down by 1 if it is `false`.
- any other event: return the state as it is.

```clojure example
(update-state initial [:set-target 25])
; => {:temp 18, :target 25, :heating? false}

(update-state initial [:tick])
; => {:temp 19, :target 21, :heating? true}

(update-state {:temp 21 :target 21 :heating? true} [:tick])
; => {:temp 20, :target 21, :heating? false}

(update-state initial [:something-else])
; => {:temp 18, :target 21, :heating? false}
```
