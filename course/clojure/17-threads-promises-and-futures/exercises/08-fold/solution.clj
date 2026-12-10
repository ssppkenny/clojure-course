(defn sum-of-squares [numbers]
  (r/fold + (r/map #(* % %) numbers)))
