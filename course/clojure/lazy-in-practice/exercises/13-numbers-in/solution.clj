(defn numbers-in [tree]
  (filterv number? (tree-seq vector? seq tree)))
