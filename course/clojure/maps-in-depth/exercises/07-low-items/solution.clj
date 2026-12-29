(defn low-items [inv limit]
  (->> inv
       (filter (fn [[_ n]] (< n limit)))
       (map key)
       sort
       vec))
