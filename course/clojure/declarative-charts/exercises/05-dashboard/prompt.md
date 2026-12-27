`chart-svg` knows `:bar` and `:line`. Write `dashboard`. It takes a **vector of specs** and the **data** (a vector of rows), and returns `[:div {:class "dashboard"} chart1 chart2 ...]`: a `:div` with the attribute map `{:class "dashboard"}`, and then one chart for each spec, **in the same order**, as separate children. A chart is what `chart-svg` returns for that spec and the data. All the charts are made from the same data.

```clojure example
(dashboard [{:type :bar :y :sales :width 10 :height 10}
            {:type :line :y :sales :width 10 :height 10}]
           [{:sales 5} {:sales 10}])
; => [:div
;     {:class "dashboard"}
;     [:svg
;      {:width 10, :height 10}
;      [:rect {:x 0.5, :y 5.0, :width 4.0, :height 5.0}]
;      [:rect {:x 5.5, :y 0.0, :width 4.0, :height 10.0}]]
;     [:svg
;      {:width 10, :height 10}
;      [:polyline {:points "0.0,5.0 10.0,0.0", :fill "none"}]]]

(dashboard [] [{:sales 5}])
; => [:div {:class "dashboard"}]
```
