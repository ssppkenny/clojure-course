(defn revenue-per-city [orders customers]
  (into {}
        (map (juxt :city :total))
        (-> (tc/inner-join orders customers :customer)
            (tc/group-by [:city])
            (tc/aggregate {:total #(reduce + (% :amount))})
            (tc/rows :as-maps))))
