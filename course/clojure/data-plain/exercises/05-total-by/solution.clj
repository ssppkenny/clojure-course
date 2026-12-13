(defn order-total [{:keys [qty price]}]
  (* qty price))

(defn revenue-per-city [orders]
  (update-vals (group-by :city orders)
               (fn [group] (reduce + (map order-total group)))))
