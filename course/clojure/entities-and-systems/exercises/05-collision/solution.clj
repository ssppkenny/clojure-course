(defn collision-system [{:keys [bullets enemies] :as world} dt]
  (let [hits (for [b bullets e enemies :when (overlap? b e)] [b e])
        dead-b (set (map first hits))
        dead-e (set (map second hits))]
    (-> world
        (assoc :bullets (vec (remove dead-b bullets))
               :enemies (vec (remove dead-e enemies)))
        (update :score + (* 10 (count dead-e))))))
