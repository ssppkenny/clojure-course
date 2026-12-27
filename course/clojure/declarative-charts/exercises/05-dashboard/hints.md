**Tools:** `into` with `map`, `chart-svg`.

```clojure
(into [:div] (map (fn [n] [:p n]) [1 2]))        ; => [:div [:p 1] [:p 2]]
```

## Steps

1. `(map #(chart-svg % data) specs)` makes the charts.
2. `(into [:div {:class "dashboard"}] charts)`.
