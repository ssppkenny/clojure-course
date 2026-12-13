(defn order-counts [orders]
  (-> orders
      (tc/group-by [:customer])
      (tc/aggregate {:n tc/row-count})))
