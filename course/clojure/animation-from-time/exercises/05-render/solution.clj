(defn glyph [s] (nth ".:oO@" (min 4 (max 0 (int (* (- s 0.5) 5))))))

(defn render-frame [scales cols]
  (mapv #(apply str (map glyph %)) (partition cols scales)))
