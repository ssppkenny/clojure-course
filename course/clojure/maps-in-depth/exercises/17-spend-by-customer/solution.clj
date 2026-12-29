(defn spend-by-customer [orders]
  (update-vals (group-by :customer orders)
               (fn [group] (reduce + (map :total group)))))
