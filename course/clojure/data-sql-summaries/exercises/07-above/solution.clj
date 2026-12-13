(defn above-average []
  {:select [:id]
   :from [:orders]
   :where [:> :amount {:select [[[:avg :amount]]]
                       :from [:orders]}]})
