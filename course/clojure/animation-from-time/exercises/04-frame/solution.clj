(defn tile-scale [mode t tile mouse]
  ((get scale-fns mode (:static scale-fns)) t tile mouse))

(defn frame [mode t tiles mouse]
  (mapv #(tile-scale mode t % mouse) tiles))
