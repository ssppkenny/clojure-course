(defn read-order [text]
  (-> (json/read-str text :key-fn keyword)
      (update :status keyword)
      (update :items set)))
