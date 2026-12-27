(defn play [state frames]
  (reduce (fn [s inputs] (step (reduce handle-input s inputs)))
          state
          frames))
