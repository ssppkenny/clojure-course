(defn read-rows [text]
  (let [[head & body] (csv/read-csv text)
        header (map keyword head)]
    (mapv #(zipmap header %) body)))
