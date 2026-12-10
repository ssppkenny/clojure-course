(defn sort-by-length! [names]
  (java.util.Collections/sort names (fn [a b] (compare (count a) (count b))))
  names)
