(defn highest-score [players]
  (reduce (fn [hi player] (max hi (:score player))) 0 players))
