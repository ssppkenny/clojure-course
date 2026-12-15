(defn derivative [f]
  (let [dx 1e-5]
    (fn [x] (/ (- (f (+ x dx)) (f x)) dx))))
