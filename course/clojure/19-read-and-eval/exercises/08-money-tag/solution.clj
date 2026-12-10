(defn parse-prices [text]
  (clojure.edn/read-string {:readers {'shop/money (fn [cents] {:cents cents})}}
                           text))
