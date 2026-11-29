(defn bmi-label [kg cm]
  (let [metres (/ cm 100.0)
        index (/ kg (* metres metres))]
    (cond
      (< index 18.5) "under"
      (< index 25) "normal"
      :else "over")))
