(defn handle-input [{:keys [width paddle] :as s} event]
  (let [move (fn [d] (assoc-in s [:paddle :x] (max 0 (min (- width (:w paddle)) (+ (:x paddle) d)))))]
    (case event
      :left (move -1)
      :right (move 1)
      s)))
