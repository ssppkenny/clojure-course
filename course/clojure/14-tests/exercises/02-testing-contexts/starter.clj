(defn find-by-name [name items]
  (some #(when (= (:name %) name) %) items))

(defn count-of [name items]
  (:count (find-by-name name items)))

(def items
  [{:name "Fern" :count 3}
   {:name "Moss" :count 10}
   {:name "Fig"  :count 1}])

;; your code: the test
