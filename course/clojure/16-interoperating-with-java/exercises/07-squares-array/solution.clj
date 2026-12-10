(defn squares-array [n]
  (let [arr (int-array n)]
    (dotimes [i n]
      (aset arr i (* i i)))
    arr))
