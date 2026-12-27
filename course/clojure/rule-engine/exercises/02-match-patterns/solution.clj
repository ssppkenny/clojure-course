(defn match-patterns [patterns facts bindings]
  (reduce (fn [bs pattern]
            (vec (for [b bs f facts :let [nb (match-pattern pattern f b)] :when nb] nb)))
          [bindings] patterns))
