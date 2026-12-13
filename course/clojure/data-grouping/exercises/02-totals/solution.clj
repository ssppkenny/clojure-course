(defn totals [orders]
  (-> orders
      (tc/group-by [:customer])
      (tc/aggregate {:total #(reduce + (% :amount))})
      (tc/order-by :total :desc)))
