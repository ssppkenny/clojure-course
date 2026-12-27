(defn over-system [{:keys [enemies player] :as world} dt]
  (if (some #(>= (+ (:y %) (:h %)) (:y player)) enemies)
    (assoc world :game-over? true)
    world))

(def systems [input-system fire-system move-system collision-system over-system])

(defn tick [world dt]
  (if (:game-over? world)
    world
    (reduce (fn [w system] (system w dt)) world systems)))
