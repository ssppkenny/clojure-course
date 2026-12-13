(defn items-and-amounts []
  {:select [:item :amount] :from [:orders]})
