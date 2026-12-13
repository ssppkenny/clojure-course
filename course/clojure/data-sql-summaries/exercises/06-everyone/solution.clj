(defn order-counts []
  {:select [:c.customer [[:count :o.id] :n]]
   :from [[:customers :c]]
   :left-join [[:orders :o] [:= :o.customer :c.customer]]
   :group-by [:c.customer]
   :order-by [[:c.customer :asc]]})
