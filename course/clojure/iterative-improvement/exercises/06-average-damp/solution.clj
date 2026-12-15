(defn average-damp [f]
  (fn [x] (/ (+ x (f x)) 2)))
