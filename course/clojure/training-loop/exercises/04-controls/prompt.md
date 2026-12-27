Write `controls`. It takes a **trainer** (a map with `:running?`, `:epoch` and `:history`, a vector of numbers) and returns hiccup: `[:div {:class "trainer"} start stop status]`, a `:div` with an attribute map and **three children**:

- `start` is `[:button {:disabled running?} "Start"]`: disabled (`true`) while the trainer is running.
- `stop` is `[:button {:disabled (not running?)} "Stop"]`: disabled when it is **not** running.
- `status` is `[:p text]`. The `text` is **one string**, made with `str` from: `"Epoch "`, the epoch number, `", accuracy "`, and the **last** number of `:history` as a whole percent with a `%` sign (multiply by 100 and round: `0.75` becomes `75%`), or `-` when the history is empty.

```clojure example
(controls {:running? false :epoch 0 :history []})
; => [:div
;     {:class "trainer"}
;     [:button {:disabled false} "Start"]
;     [:button {:disabled true} "Stop"]
;     [:p "Epoch 0, accuracy -"]]

(controls {:running? true :epoch 3 :history [0.25 0.5 0.75]})
; => [:div
;     {:class "trainer"}
;     [:button {:disabled true} "Start"]
;     [:button {:disabled false} "Stop"]
;     [:p "Epoch 3, accuracy 75%"]]
```
