(defn search [{:keys [customer min-amount]}]
  (cond-> {:select [:id] :from [:orders]}
    customer (h/where [:= :customer customer])
    min-amount (h/where [:>= :amount min-amount])))
