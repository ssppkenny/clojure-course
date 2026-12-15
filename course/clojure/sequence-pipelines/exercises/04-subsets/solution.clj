(defn subsets [items]
  (if (empty? items)
    [[]]
    (let [others (subsets (rest items))]
      (concat others (map #(cons (first items) %) others)))))
