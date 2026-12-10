(defn countdown [n]
  (loop [i n
         acc []]
    (if (zero? i)
      acc
      (recur (dec i) (conj acc i)))))
