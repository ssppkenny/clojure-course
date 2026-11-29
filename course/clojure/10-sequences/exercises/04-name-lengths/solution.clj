(defn name-lengths [plants]
  (map (comp count :name) plants))
