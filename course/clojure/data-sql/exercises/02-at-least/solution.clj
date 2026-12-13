(defn orders-from [minimum]
  {:select [:id]
   :from [:orders]
   :where [:>= :amount minimum]})
