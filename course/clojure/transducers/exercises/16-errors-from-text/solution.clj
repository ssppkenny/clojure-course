(defn errors-from-text [text n]
  (with-open [r (java.io.BufferedReader. (java.io.StringReader. text))]
    (into []
          (comp (map #(str/split % #" " 2))
                (filter #(= "ERROR" (first %)))
                (keep second)
                (take n))
          (line-seq r))))
