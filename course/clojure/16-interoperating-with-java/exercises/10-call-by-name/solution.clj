(import '[clojure.java.api Clojure])

(defn call-by-name [ns-name fn-name & args]
  (let [require-fn (Clojure/var "clojure.core" "require")]
    (require-fn (Clojure/read ns-name))
    (apply (Clojure/var ns-name fn-name) args)))
