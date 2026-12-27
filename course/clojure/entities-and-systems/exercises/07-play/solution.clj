(defn play [world frames]
  (reduce (fn [w pressed] (tick (assoc w :pressed pressed) 1)) world frames))
