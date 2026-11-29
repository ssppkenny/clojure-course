(defn square-later [x]
  (go (do (<! (timeout 300))
          (* x x))))

(defn parallel-squares [items]
  (chan)) ; your code
