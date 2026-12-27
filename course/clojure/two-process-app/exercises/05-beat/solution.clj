(defn beat? [history energy]
  (and (>= (count history) 3)
       (> energy (* 1.3 (/ (reduce + history) (double (count history)))))))
