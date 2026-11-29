(defn slow-parse [s]
  (Thread/sleep 200)
  (try (Long/parseLong s)
       (catch NumberFormatException _ nil)))

(defn parse-numbers [strings]
  (chan)) ; your code
