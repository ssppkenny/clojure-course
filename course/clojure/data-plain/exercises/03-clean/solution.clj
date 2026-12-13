(defn clean [orders]
  (->> orders
       (filter :price)
       (mapv #(update % :qty (fnil identity 1)))))
