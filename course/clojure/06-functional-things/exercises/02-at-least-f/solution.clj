(defn at-least-f [min-score]
  (fn [player]
    (when (>= (:score player) min-score)
      player)))
