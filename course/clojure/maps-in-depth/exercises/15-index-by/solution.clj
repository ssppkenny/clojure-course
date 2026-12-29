(defn index-by [f items]
  (zipmap (map f items) items))
