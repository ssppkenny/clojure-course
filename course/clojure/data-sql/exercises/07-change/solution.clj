(defn add-order [customer item amount]
  {:insert-into :orders
   :values [{:customer customer :item item :amount amount}]})

(defn ship [id date]
  {:update :orders
   :set {:shipped date}
   :where [:= :id id]})
