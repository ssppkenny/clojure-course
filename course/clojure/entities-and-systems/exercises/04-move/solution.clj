(defn move-system [world dt]
  (-> world
      (update :bullets
              (fn [bs] (vec (for [b bs
                                  :let [b (update b :y - (* bullet-speed dt))]
                                  :when (pos? (+ (:y b) (:h b)))]
                              b))))
      (update :enemies (fn [es] (mapv #(update % :y + (* enemy-speed dt)) es)))))
