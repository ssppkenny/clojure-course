(defn permutations [items]
  (if (empty? items)
    [[]]
    (for [x items
          p (permutations (remove #{x} items))]
      (cons x p))))
