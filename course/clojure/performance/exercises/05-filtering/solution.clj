(defn filtering [pred]
  (fn [rf]
    (fn
      ([] (rf))
      ([result] (rf result))
      ([result x] (if (pred x) (rf result x) result)))))
