(defn total-steps [days]
  (loop [days days total 0]
    (if (empty? days)
      total
      (recur (rest days)
             (+ total (:steps (first days)))))))
