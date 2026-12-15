(defn euler-transform [s]
  (map (fn [[s0 s1 s2]]
         (- s2 (/ (* (- s2 s1) (- s2 s1))
                  (+ s0 (* -2 s1) s2))))
       (partition 3 1 s)))
