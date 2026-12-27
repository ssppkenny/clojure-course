(defmethod chart-svg :line [{:keys [y width height] :as spec} data]
  (let [n (count data)
        step (/ width (double (max 1 (dec n))))
        scale (linear [0 (apply max (map y data))] [height 0])
        points (map-indexed (fn [i row] (str (* i step) "," (scale (y row)))) data)]
    [:svg {:width width :height height}
     [:polyline {:points (clojure.string/join " " points) :fill "none"}]]))
