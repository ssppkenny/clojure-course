(defn with-city []
  {:select [:o.id :c.city]
   :from [[:orders :o]]
   :join [[:customers :c] [:= :o.customer :c.customer]]
   :order-by [[:o.id :asc]]})
