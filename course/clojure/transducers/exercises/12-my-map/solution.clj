(defn my-map [f]
  (fn [rf]
    (fn
      ([] (rf))
      ([result] (rf result))
      ([result x] (rf result (f x))))))
