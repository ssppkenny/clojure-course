(defn bounce-paddle [{:keys [height paddle ball] :as s}]
  (let [{:keys [x y dy]} ball
        hit? (and (>= y (dec height)) (pos? dy)
                  (<= (:x paddle) x (dec (+ (:x paddle) (:w paddle)))))]
    (if hit?
      (-> s (assoc-in [:ball :y] (- height 2)) (assoc-in [:ball :dy] -1) (update :score inc))
      s)))

(defn check-miss [{:keys [height ball] :as s}]
  (if (and (>= (:y ball) (dec height)) (pos? (:dy ball)))
    (assoc s :running? false)
    s))
