(defn move-ball [{:keys [ball] :as s}]
  (assoc s :ball (-> ball (update :x + (:dx ball)) (update :y + (:dy ball)))))
