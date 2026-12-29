(defn apply-orders [inv orders]
  (->> orders
       (reduce (fn [stock {:keys [item qty]}]
                 (update stock item (fnil + 0) qty))
               inv)
       (into {} (filter (fn [[_ n]] (pos? n))))))
