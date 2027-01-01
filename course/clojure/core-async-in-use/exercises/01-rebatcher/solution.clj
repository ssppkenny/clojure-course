(defn rebatcher [n]
  (comp cat (partition-all n)))
