(defn top-words [text n]
  (->> (clojure.string/lower-case text)
       (re-seq #"[a-z]+")
       frequencies
       (sort-by val >)
       (take n)
       vec))
