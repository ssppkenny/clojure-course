(defn total-later [orders]
  (future (apply + (map :total orders))))
