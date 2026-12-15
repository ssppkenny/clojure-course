(defn sqrt-damped [x]
  (fixed-point (average-damp #(/ x %)) 1.0 1e-9))
