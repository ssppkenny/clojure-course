(defn analyse [state spectrum]
  (let [energy (reduce + (map #(* % %) spectrum))
        beat (beat? (:history state) energy)
        h (conj (:history state) energy)
        h (if (> (count h) 5) (subvec h (- (count h) 5)) h)]
    {:history h
     :beats (if beat (inc (:beats state)) (:beats state))
     :beat? beat}))
