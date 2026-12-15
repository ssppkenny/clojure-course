(defn run [text]
  (evaluate (read-string text) primitives))
