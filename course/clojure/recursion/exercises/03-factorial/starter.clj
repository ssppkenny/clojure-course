(defn factorial [n]
  (if (zero? n)
    1
    (* n (recur (dec n)))))
