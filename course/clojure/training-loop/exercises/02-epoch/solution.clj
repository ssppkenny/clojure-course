(defn train-epoch [model data lr]
  (reduce (fn [m ex] (learn-one m lr ex)) model data))
