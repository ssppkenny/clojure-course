`dashboard` is defined. A **brush** is a range `[from to]` of row numbers that the user has selected on one chart. Write two functions.

**`visible`** takes the **data** (a vector) and a range `[from to]`, and returns the rows from index `from` up to, but **not including**, index `to`. If `to` is more than the number of rows, it stops at the end.

**`synced-dashboard`** takes the **specs**, the **data** and the range, and returns the dashboard (as `dashboard` does) of the **visible** rows only, so that all the charts show the same slice.

```clojure example
(visible [10 20 30 40] [1 3])
; => [20 30]

(visible [10 20 30 40] [2 10])
; => [30 40]

(synced-dashboard [{:type :line :y :sales :width 10 :height 10}]
                  [{:sales 5} {:sales 10} {:sales 20}]
                  [1 3])
; => [:div
;     {:class "dashboard"}
;     [:svg
;      {:width 10, :height 10}
;      [:polyline {:points "0.0,5.0 10.0,0.0", :fill "none"}]]]
```
