(defn visible [data [from to]]
  (subvec data from (min to (count data))))

(defn synced-dashboard [specs data brush]
  (dashboard specs (visible data brush)))
