(def scale-fns
  {:static (fn [t tile mouse] 1.0)
   :horizontal (fn [t {:keys [cx]} [mx _]]
                 (wave t (/ (Math/abs (- cx mx)) 10.0)))
   :radial (fn [t {:keys [cx cy]} [mx my]]
             (let [dx (- cx mx) dy (- cy my)]
               (wave t (/ (Math/sqrt (+ (* dx dx) (* dy dy))) 10.0))))})
