(defn fire-system [{:keys [pressed bullets player] :as world} dt]
  (if (and (contains? pressed :fire) (empty? bullets))
    (update world :bullets conj {:x (:x player) :y (dec (:y player)) :w 1 :h 1})
    world))
