(defn run-sketch [{:keys [setup update draw]} n]
  (mapv draw (take n (iterate update (setup)))))
