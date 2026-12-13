(defn overview []
  {:select [[[:count :*] :n]
            [[:sum :amount] :total]]
   :from [:orders]})
