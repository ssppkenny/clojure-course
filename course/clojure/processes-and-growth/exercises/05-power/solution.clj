(defn power [b n]
  (cond
    (zero? n) 1
    (even? n) (let [half (power b (quot n 2))] (*' half half))
    :else     (*' b (power b (dec n)))))
