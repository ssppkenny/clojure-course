(defn bounce-walls [{:keys [width] :as s}]
  (let [{:keys [x y dx dy]} (:ball s)
        [x dx] (cond (< x 0) [0 (- dx)] (>= x width) [(dec width) (- dx)] :else [x dx])
        [y dy] (if (< y 0) [0 (- dy)] [y dy])]
    (assoc s :ball {:x x :y y :dx dx :dy dy})))
