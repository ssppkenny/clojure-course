(defn count-where [pred xs]
  (transduce (filter pred)
             (completing (fn [n _] (inc n)))
             0
             xs))
