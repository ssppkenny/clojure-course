(defn update-state [state]
  (-> state
      (update :frame inc)
      (update :shapes #(mapv update-shape %))))
