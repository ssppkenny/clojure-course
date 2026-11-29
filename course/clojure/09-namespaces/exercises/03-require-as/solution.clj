(require '[clojure.string :as string])

(defn shout [s]
  (str (string/upper-case s) "!"))
