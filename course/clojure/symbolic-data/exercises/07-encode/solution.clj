(defn encode-symbol [sym tree]
  (cond
    (leaf? tree) []
    (some #{sym} (tree-symbols (:left tree))) (into [0] (encode-symbol sym (:left tree)))
    :else (into [1] (encode-symbol sym (:right tree)))))

(defn encode [message tree]
  (vec (mapcat #(encode-symbol % tree) message)))
