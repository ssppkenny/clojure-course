(def ^:dynamic *indent* 0)

(defn show [text]
  (println (str (apply str (repeat *indent* " ")) text)))
