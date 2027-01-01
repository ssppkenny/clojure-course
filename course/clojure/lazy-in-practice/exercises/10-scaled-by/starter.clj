(defn scaled-by [factor xs]
  (binding [*scale* factor]
    (map #(* % *scale*) xs)))
