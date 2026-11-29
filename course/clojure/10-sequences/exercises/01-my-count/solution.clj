(defn my-count [col]
  (loop [n 0 s (seq col)]
    (if (seq s)
      (recur (inc n) (rest s))
      n)))
