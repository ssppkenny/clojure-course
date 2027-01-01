(defn visible [stock]
  (into {}
        (comp (filter (fn [[_ n]] (pos? n)))
              (map (fn [[k n]] [(name k) n])))
        stock))
