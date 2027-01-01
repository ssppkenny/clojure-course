(defn render-all [items fetch]
  (let [queries (into []
                      (comp (mapcat (fn [[c p]] ((:query c) p)))
                            (distinct))
                      items)
        data (fetch queries)]
    (mapv (fn [[c p]] ((:render c) p data)) items)))
