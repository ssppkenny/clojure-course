(defn feeders [connections node]
  (into #{}
        (comp (filter (fn [[_ targets]] (some #{node} targets)))
              (map key))
        connections))
