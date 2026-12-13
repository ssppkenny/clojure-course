(defn outliers [xs]
  (let [m (transduce identity k/mean xs)
        sd (transduce identity k/standard-deviation-p xs)]
    (filterv #(> (abs (- % m)) (* 2 sd)) xs)))
