(defn oldest [ds n]
  (-> ds
      (tc/order-by :age :desc)
      (tc/head n)
      (:name)
      (vec)))
