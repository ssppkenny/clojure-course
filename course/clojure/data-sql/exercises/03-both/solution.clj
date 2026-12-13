(defn orders-of [customer item]
  {:select [:id]
   :from [:orders]
   :where [:and
           [:= :customer customer]
           [:= :item item]]})
