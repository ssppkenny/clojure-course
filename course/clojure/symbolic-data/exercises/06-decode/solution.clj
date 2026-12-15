(defn decode [bits tree]
  (loop [bits bits, node tree, out []]
    (cond
      (leaf? node) (recur bits tree (conj out (:symbol node)))
      (empty? bits) out
      :else (recur (rest bits)
                   (if (zero? (first bits)) (:left node) (:right node))
                   out))))
