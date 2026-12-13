(defn predict-rent [flats size]
  (let [line (transduce identity (k/simple-linear-regression :m2 :rent) flats)]
    (p/measure line size)))
