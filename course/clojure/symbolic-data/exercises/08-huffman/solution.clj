(defn huffman-tree [pairs]
  (loop [trees (sort-by tree-weight (map (fn [[s w]] (make-leaf s w)) pairs))]
    (if (= 1 (count trees))
      (first trees)
      (let [[a b & more] trees]
        (recur (sort-by tree-weight (cons (make-node a b) more)))))))
