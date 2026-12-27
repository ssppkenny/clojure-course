Reagent lets you write `[player-card p]`: a vector whose first item is a **function** instead of a keyword. You will write the part that makes it work. `expand` takes hiccup (any value) and returns **plain hiccup**: the same thing, with no functions left in it.

The rules, for the value `x` that you get:

1. If `x` is a **vector whose first item is a function** (test it with `fn?`), call that function with the other items as arguments, and `expand` the result: `(expand (apply f args))`.
2. Any other vector is a normal element. Keep its tag and its attribute map (if its second item is a map) exactly as they are, and `expand` each of its **children**.
   A child that is a **sequence** (what `for` returns) is not kept as one item: its items are spliced in, each one expanded, as if they had been written one after the other in the vector.
3. Everything else (a string, a number, `nil`) is returned as it is.

`player-card`, `player-cards` and `app` are defined (components are functions that return hiccup).

```clojure example
(expand [:p "hi"])
; => [:p "hi"]

(expand [:ul (for [x ["a" "b"]] [:li x])])
; => [:ul [:li "a"] [:li "b"]]

(expand [player-card {:name "Ann" :team "Red" :points 12}])
; => [:div {:class "card"} [:h3 "Ann"] [:p "Red" " - " 12 " points"]]

(expand [:div {:class "x"} [player-card {:name "Bo" :team "Blue" :points 3}]])
; => [:div
;     {:class "x"}
;     [:div {:class "card"} [:h3 "Bo"] [:p "Blue" " - " 3 " points"]]]
```
