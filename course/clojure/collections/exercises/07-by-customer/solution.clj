(defn biggest-order [orders]
  (update-vals (group-by :customer orders)
               (fn [group] (apply max (map :total group)))))
