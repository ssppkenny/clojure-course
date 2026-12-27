(defn render [{:keys [width height ball paddle]}]
  (vec (for [y (range height)]
         (apply str (for [x (range width)]
                      (cond (and (= x (:x ball)) (= y (:y ball))) "o"
                            (and (= y (dec height)) (<= (:x paddle) x (dec (+ (:x paddle) (:w paddle))))) "="
                            :else "."))))))
