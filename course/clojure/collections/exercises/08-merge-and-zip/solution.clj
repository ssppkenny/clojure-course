(defn price-list [names prices]
  (zipmap names prices))

(defn combine-stock [& warehouses]
  (apply merge-with + warehouses))
