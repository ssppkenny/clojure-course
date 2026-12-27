(defn wave [t phase]
  (+ 1.0 (* 0.5 (Math/sin (- t phase)))))
