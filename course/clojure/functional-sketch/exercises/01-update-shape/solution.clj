(defn update-shape [{:keys [x y dx dy] :as s}]
  (assoc s :x (mod (+ x dx) 100) :y (mod (+ y dy) 100)))
