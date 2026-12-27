(defn states [init events]
  (vec (reductions update-state init events)))
