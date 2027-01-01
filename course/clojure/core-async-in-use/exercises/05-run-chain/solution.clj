(defn run-chain [chain ctx]
  (let [down (reduce (fn [c i] (if-let [f (:enter i)] (f c) c))
                     ctx
                     chain)]
    (reduce (fn [c i] (if-let [f (:leave i)] (f c) c))
            down
            (reverse chain))))
