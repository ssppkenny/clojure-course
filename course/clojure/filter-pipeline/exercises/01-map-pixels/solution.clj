(defn luma [[r g b]]
  (long (Math/round (+ (* 0.299 r) (* 0.587 g) (* 0.114 b)))))

(defn map-pixels [f frame]
  (mapv #(mapv f %) frame))
