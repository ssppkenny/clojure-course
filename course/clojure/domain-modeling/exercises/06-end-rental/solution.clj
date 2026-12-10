(defn end-rental [rental bike end]
  (let [minutes (- end (:start rental))]
    {:rental (assoc rental :end end :minutes minutes)
     :bike (assoc bike
                  :status :docked
                  :battery (max 0 (- (:battery bike) (quot minutes 5))))}))
