`linear` is defined. A **spec** is a map that describes a chart: `:y` is the **key** of the value in each row (for example `:sales`), and `:width` and `:height` are the size of the chart. Write `bars`. It takes a spec and a **vector of rows** (maps) and returns a **vector of rects**, one for each row, in order. A rect is `[:rect {:x .. :y .. :width .. :height ..}]`: a hiccup vector with an attribute map.

- Each row has a **slot**: `width / n`, where `n` is the number of rows (use a double). The bar is 80% of the slot wide (`:width` is `slot × 0.8`) and starts at `:x` = `i × slot + slot × 0.1`, where `i` is the number of the row, from 0.
- The **height** of the bar comes from a `linear` scale from the domain `[0 max]` (`max` is the biggest value of `:y` in all the rows) to the range `[0 height]`.
- The rect's `:y` is the chart's height minus the bar height, so that the bars stand on the bottom.
- With no rows, the result is `[]`.

```clojure example
(bars {:y :sales :width 100 :height 50} [{:sales 10} {:sales 20}])
; => [[:rect {:x 5.0, :y 25.0, :width 40.0, :height 25.0}]
;     [:rect {:x 55.0, :y 0.0, :width 40.0, :height 50.0}]]

(bars {:y :sales :width 100 :height 50} [])
; => []
```
