(defn second-track [{album :album [_ {title :title}] :tracks}]
  (str album ": " title))
