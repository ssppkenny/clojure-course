(defn total-paid [orders]
  (transduce (comp (filter :paid?) (map :total)) + orders))
