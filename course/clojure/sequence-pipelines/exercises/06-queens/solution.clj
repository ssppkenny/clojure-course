(defn queens [n]
  (reduce (fn [solutions _]
            (for [placed solutions
                  row (range n)
                  :when (safe? placed row)]
              (conj placed row)))
          [[]]
          (range n)))
