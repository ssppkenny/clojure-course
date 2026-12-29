(defn to-cents [prices]
  (update-vals prices (fn [p] (Math/round (* 100.0 p)))))
