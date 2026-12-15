(defn my-sqrt [x]
  (->> (iterate #(improve-guess x %) 1.0)
       (filter #(good-enough? x %))
       first))
