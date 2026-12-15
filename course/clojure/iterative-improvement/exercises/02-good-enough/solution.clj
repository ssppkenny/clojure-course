(defn good-enough? [x guess]
  (< (abs (- (* guess guess) x)) 0.001))
