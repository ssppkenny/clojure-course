(defn totals []
  {:select [:customer [[:sum :amount] :total]]
   :from [:orders]
   :group-by [:customer]
   :order-by [[:total :desc]]})
