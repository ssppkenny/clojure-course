(defn my-map [f coll]
  (when (seq coll)
    (cons (f (first coll))
          (lazy-seq (my-map f (rest coll))))))
