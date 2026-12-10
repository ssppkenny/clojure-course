(defn clean-tags [tags]
  (into #{}
        (comp (map clojure.string/trim)
              (remove clojure.string/blank?)
              (map clojure.string/lower-case))
        tags))
