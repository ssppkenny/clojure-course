(defn days-to-reach [goal daily]
  (first (keep-indexed (fn [i total] (when (>= total goal) (inc i)))
                       (rest (reductions + 0 daily)))))
