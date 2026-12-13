(defn largest [n]
  {:select [:id :amount]
   :from [:orders]
   :order-by [[:amount :desc]]
   :limit n})
