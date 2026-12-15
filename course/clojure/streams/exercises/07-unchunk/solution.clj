(defn unchunk [s]
  (lazy-seq
    (when-let [s (seq s)]
      (cons (first s) (unchunk (rest s))))))
