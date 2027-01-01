(defn safe-inverses [xs]
  (mapv (fn [x]
          (try (/ 1 x)
               (catch ArithmeticException e :div-by-zero)))
        xs))
