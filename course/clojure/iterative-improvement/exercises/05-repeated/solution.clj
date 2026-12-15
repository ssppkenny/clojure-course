(defn repeated [f n]
  (apply comp (repeat n f)))
