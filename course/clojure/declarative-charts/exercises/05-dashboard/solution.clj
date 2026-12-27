(defn dashboard [specs data]
  (into [:div {:class "dashboard"}] (map #(chart-svg % data)) specs))
