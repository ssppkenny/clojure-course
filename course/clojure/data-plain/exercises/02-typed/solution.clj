(defn typed [row]
  (-> row
      (update :qty parse-long)
      (update :price parse-double)))
