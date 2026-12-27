A **multimethod** picks the code to run from a value computed from its arguments. `bars` is defined, and the multimethod `chart-svg` is declared: `(defmulti chart-svg (fn [spec data] (:type spec)))`. It looks at the `:type` of the spec. You add **methods** to it, one for each type, with `(defmethod chart-svg :the-type [spec data] ...)`. Write two methods.

- The method for **`:bar`** returns `[:svg {:width w :height h} rect1 rect2 ...]`: an `:svg` vector with an attribute map that has the `:width` and `:height` of the spec, followed by the rects that `bars` returns for the spec and the data, as separate children (not as one vector).
- The method for **`:default`** (it runs for every type that has no method of its own) throws `(ex-info "unknown chart type :pie" {...})`: the message is `"unknown chart type "` followed by the type.

```clojure example
(chart-svg {:type :bar :y :sales :width 100 :height 50} [{:sales 10} {:sales 20}])
; => [:svg
;     {:width 100, :height 50}
;     [:rect {:x 5.0, :y 25.0, :width 40.0, :height 25.0}]
;     [:rect {:x 55.0, :y 0.0, :width 40.0, :height 50.0}]]

(try (chart-svg {:type :pie} []) (catch Exception e (ex-message e)))
; => "unknown chart type :pie"
```
