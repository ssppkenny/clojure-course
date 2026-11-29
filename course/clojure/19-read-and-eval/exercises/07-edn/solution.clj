(require '[clojure.edn :as edn])

(defn safe-read [s]
  (edn/read-string s))
