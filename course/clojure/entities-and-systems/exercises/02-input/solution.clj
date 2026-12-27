(defn input-system [{:keys [pressed width player] :as world} dt]
  (let [dx (+ (if (contains? pressed :left) -1 0) (if (contains? pressed :right) 1 0))
        x (max 0 (min (- width (:w player)) (+ (:x player) (* dx player-speed dt))))]
    (assoc-in world [:player :x] x)))
