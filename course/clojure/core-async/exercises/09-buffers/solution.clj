(defn last-n [n items]
  (let [c (chan (a/sliding-buffer n))]
    (doseq [x items] (offer! c x))
    (close! c)
    (a/<!! (a/into [] c))))

(defn first-n [n items]
  (let [c (chan (a/dropping-buffer n))]
    (doseq [x items] (offer! c x))
    (close! c)
    (a/<!! (a/into [] c))))
