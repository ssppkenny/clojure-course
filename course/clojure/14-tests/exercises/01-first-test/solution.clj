(defn find-by-name [name items]
  (some #(when (= (:name %) name) %) items))

(def items
  [{:name "Fern" :count 3}
   {:name "Moss" :count 10}
   {:name "Fig"  :count 1}])

(deftest test-finding
  (is (= "Moss" (:name (find-by-name "Moss" items))))
  (is (nil? (find-by-name "Rose" items))))
