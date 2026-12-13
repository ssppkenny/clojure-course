(defn with-total [ds]
  (tc/map-columns ds :total [:qty :price] *))
