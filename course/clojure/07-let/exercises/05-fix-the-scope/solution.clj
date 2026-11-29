(defn label [plant]
  (let [name (:name plant)
        height (:height plant)]
    (str name ", " height " cm")))
