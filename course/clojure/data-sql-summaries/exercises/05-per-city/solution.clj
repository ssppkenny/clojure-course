(defn revenue-per-city []
  {:select [:c.city [[:sum :o.amount] :total]]
   :from [[:orders :o]]
   :join [[:customers :c] [:= :o.customer :c.customer]]
   :group-by [:c.city]
   :order-by [[:total :desc]]})
