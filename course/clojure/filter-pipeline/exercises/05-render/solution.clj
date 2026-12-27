(defn render-ascii [frame]
  (mapv (fn [row] (apply str (map (fn [px] (nth ramp (quot (* (first px) 10) 256))) row))) frame))

(def renderers {:ascii render-ascii :values render-values})

(defn render [renderer frame]
  ((get renderers renderer render-ascii) frame))
