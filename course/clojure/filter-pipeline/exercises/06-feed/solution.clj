(defn process-feed [settings items]
  (->> (reductions (fn [[s _] {:keys [frame events]}]
                     (let [s2 (reduce update-settings s events)]
                       [s2 (render (:renderer s2) (apply-pipeline (:steps s2) frame))]))
                   [settings nil]
                   items)
       rest
       (mapv second)))
