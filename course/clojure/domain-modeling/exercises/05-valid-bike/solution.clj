(s/def :bike/model #{:city :cargo :e-bike})
(s/def :bike/battery (s/int-in 0 101))
(s/def :bike/bike (s/keys :req-un [:bike/model :bike/battery]))

(defn make-bike [id model battery]
  (let [bike {:id id :model model :battery battery}]
    (when-not (s/valid? :bike/bike bike)
      (throw (ex-info "invalid bike" {:problems (s/explain-data :bike/bike bike)})))
    bike))
