(defn element [{:keys [op] :as c}]
  (case op
    :background [:rect {:width 100 :height 100 :fill (str "hsl(" (:hue c) ",50%,20%)")}]
    :circle [:circle {:cx (:x c) :cy (:y c) :r (:r c) :fill (str "hsl(" (:hue c) ",80%,60%)")}]
    :line [:line {:x1 (:x1 c) :y1 (:y1 c) :x2 (:x2 c) :y2 (:y2 c) :stroke "white"}]))

(defn ->svg [commands]
  (into [:svg {:viewBox "0 0 100 100"}] (map element) commands))
