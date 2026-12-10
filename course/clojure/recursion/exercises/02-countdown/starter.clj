(defn countdown [n]
  (if (zero? n)
    []
    (vec (cons n (countdown (dec n))))))
