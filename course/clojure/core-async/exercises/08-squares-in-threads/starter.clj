(defn slow-square [x]
  (Thread/sleep 200)
  (* x x))

(defn squares-in-threads [items]
  (chan)) ; your code
