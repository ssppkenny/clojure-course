**Tools:** `defmethod` with destructuring in its arguments, `into`, `throw`, `ex-info`, `str`.

```clojure
(defmulti area (fn [shape] (:kind shape)))
(defmethod area :square [{:keys [side]}] (* side side))
(defmethod area :default [_] 0)
(area {:kind :square :side 3})        ; => 9
```

## Steps

1. `(defmethod chart-svg :bar [{:keys [width height] :as spec} data] ...)`.
2. `(into [:svg {:width width :height height}] (bars spec data))`.
3. `(defmethod chart-svg :default [spec _] (throw (ex-info (str "unknown chart type " (:type spec)) {})))`.
