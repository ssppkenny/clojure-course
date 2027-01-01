(defn scaled-by [factor xs]
  (binding [*scale* factor]
    (mapv #(* % *scale*) xs)))
