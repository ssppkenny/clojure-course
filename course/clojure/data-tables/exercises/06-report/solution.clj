(defn oslo-report [ds]
  (-> ds
      (tc/select-rows #(= "Oslo" (:city %)))
      (tc/order-by :age)
      (tc/select-columns [:name :age])))
