(defn slow-square [x]
  (Thread/sleep 200)
  (* x x))

(defn squares-in-threads [items]
  (let [chans (mapv (fn [x] (a/thread (slow-square x))) items)]
    (a/thread (mapv a/<!! chans))))
