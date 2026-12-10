(defn parse-time [s]
  (when-let [[_ h m] (re-matches #"(\d{1,2}):(\d{2})" s)]
    [(parse-long h) (parse-long m)]))
