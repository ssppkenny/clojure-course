Write `player-card`. It takes a **player** (a map with three keys: `:name` (a string), `:team` (a string) and `:points` (a number)) and returns **hiccup**.

The result is a `:div` with the attribute map `{:class "card"}` and two children: an `:h3` that holds the name, and a `:p` that holds four items one after the other: the team, the string `" - "`, the points, and the string `" points"`.

```clojure example
(player-card {:name "Ann" :team "Red" :points 12})
; => [:div {:class "card"} [:h3 "Ann"] [:p "Red" " - " 12 " points"]]
```
