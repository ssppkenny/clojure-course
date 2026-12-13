(defn adults [ds]
  (tc/select-rows ds #(>= (:age %) 18)))
