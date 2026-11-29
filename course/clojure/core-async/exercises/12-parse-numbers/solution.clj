(defn slow-parse [s]
  (Thread/sleep 200)
  (try (Long/parseLong s)
       (catch NumberFormatException _ nil)))

(defn parse-numbers [strings]
  (let [out (chan 8)]
    (a/pipeline-blocking 4 out (keep slow-parse) (a/to-chan! strings))
    (a/into [] out)))
