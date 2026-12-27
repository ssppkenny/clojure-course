(defn match-patterns [patterns facts bindings]
  (reduce (fn [bs pattern]
            (if (and (vector? pattern) (= :not (first pattern)))
              (vec (filter (fn [b] (empty? (match-patterns [(second pattern)] facts b))) bs))
              (vec (for [b bs f facts :let [nb (match-pattern pattern f b)] :when nb] nb))))
          [bindings] patterns))
