(defn bars [{:keys [y width height]} data]
  (if (empty? data)
    []
    (let [n (count data)
          slot (/ width (double n))
          scale (linear [0 (apply max (map y data))] [0 height])]
      (vec (map-indexed
            (fn [i row]
              (let [h (scale (y row))]
                [:rect {:x (+ (* i slot) (* slot 0.1)) :y (- height h)
                        :width (* slot 0.8) :height h}]))
            data)))))
