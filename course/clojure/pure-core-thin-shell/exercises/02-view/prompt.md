Write `view`. It takes a **state** (a map, as in exercise 1) and returns **hiccup**: a vector that stands for a piece of HTML.

For this state the result is the vector below. Read it slowly, because every part has a place:

```clojure example
(view {:temp 18 :target 21 :heating? true})
; => [:div
;     {:class "thermostat"}
;     [:p "Now: " 18]
;     [:p "Target: " 21]
;     [:p {:class "on"} "Heating"]]
```

- The whole thing is a `:div` vector. Its second item is the **attribute map** `{:class "thermostat"}`. After it come three children, each a `:p` vector.
- Child 1: `[:p "Now: " temp]`. The first child of the `:p` is the string `"Now: "`, then the number `:temp` of the state.
- Child 2: `[:p "Target: " target]`, in the same way, with the string `"Target: "` and the `:target` of the state.
- Child 3: a `:p` with an **attribute map** and **one text child**. When `:heating?` is `true`, the attribute map is `{:class "on"}` and the text is the string `"Heating"`.
  When `:heating?` is `false`, the attribute map is `{:class "off"}` and the text is the string `"Idle"`. The attribute map comes first, right after `:p`; the text is a separate item after it, **not** inside the map.

For a thermostat that is not heating:

```clojure example
(view {:temp 18 :target 21 :heating? false})
; => [:div
;     {:class "thermostat"}
;     [:p "Now: " 18]
;     [:p "Target: " 21]
;     [:p {:class "off"} "Idle"]]
```
