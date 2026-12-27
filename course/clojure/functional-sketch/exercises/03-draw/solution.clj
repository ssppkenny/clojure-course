(defn draw-shapes [{:keys [shapes]}]
  (mapv (fn [{:keys [x y hue]}] {:op :circle :x x :y y :r 5 :hue hue}) shapes))

(defn draw [state]
  (into [{:op :background :hue 240}] (draw-shapes state)))
