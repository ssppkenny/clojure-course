(defn sale-price
  ([price] (sale-price price 0.1))
  ([price discount] (* price (- 1 discount))))
