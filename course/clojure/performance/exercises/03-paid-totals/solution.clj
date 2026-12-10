(def paid-totals
  (comp (filter :paid) (map :total)))

(defn paid-sum [orders]
  (transduce paid-totals + 0 orders))
