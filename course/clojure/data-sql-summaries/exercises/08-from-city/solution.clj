(defn orders-from-city [city]
  {:select [:o.id :o.item]
   :from [[:orders :o]]
   :join [[:customers :c] [:= :o.customer :c.customer]]
   :where [:= :c.city city]
   :order-by [[:o.id :asc]]})
