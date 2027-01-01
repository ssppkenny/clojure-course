(defn steps-until [limit xs]
  (transduce (comp (running-sum) (take-while #(<= % limit)))
             (completing (fn [n _] (inc n)))
             0
             xs))
