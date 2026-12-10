(defn unchunk [coll]
  (lazy-seq
    (when-let [s (seq coll)]
      (cons (first s) (unchunk (rest s))))))
