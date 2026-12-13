(defn waiting []
  {:select [:id :customer]
   :from [:orders]
   :where [:= :shipped nil]
   :order-by [[:id :asc]]})
