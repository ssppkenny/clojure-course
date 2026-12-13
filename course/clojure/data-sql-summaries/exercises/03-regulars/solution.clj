(defn regulars [n]
  {:select [:customer]
   :from [:orders]
   :group-by [:customer]
   :having [:>= [:count :*] n]})
