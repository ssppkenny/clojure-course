(defn linear [[d0 d1] [r0 r1]]
  (fn [v] (+ r0 (* (- r1 r0) (/ (- v d0) (double (- d1 d0)))))))
