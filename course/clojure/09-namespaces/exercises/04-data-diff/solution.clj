(require 'clojure.data)

(defn only-in-first [a b]
  (first (clojure.data/diff a b)))
