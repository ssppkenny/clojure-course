(defn all-names [person]
  (cons (:name person)
        (mapcat all-names (:reports person))))
