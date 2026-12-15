(defn safe? [placed row]
  (let [col (count placed)]
    (every? (fn [[c r]]
              (and (not= r row)
                   (not= (abs (- r row)) (- col c))))
            (map-indexed vector placed))))
