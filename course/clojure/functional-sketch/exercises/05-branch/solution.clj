(defn branch [x y len angle depth]
  (if (zero? depth)
    []
    (let [x2 (+ x (* len (Math/cos angle)))
          y2 (+ y (* len (Math/sin angle)))]
      (into [{:op :line :x1 x :y1 y :x2 x2 :y2 y2}]
            (concat (branch x2 y2 (* len 0.7) (- angle 0.5) (dec depth))
                    (branch x2 y2 (* len 0.7) (+ angle 0.5) (dec depth)))))))
