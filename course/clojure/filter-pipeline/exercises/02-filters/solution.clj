(def filters
  {:invert (fn [_] (fn [px] (mapv #(- 255 %) px)))
   :grayscale (fn [_] (fn [px] (let [g (luma px)] [g g g])))
   :threshold (fn [{:keys [level]}]
                (fn [px] (if (>= (luma px) level) [255 255 255] [0 0 0])))
   :brightness (fn [{:keys [amount]}]
                 (fn [px] (mapv #(max 0 (min 255 (+ % amount))) px)))})
