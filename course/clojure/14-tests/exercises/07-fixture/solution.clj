(def basket (atom []))

(deftest adding-one
  (swap! basket conj :apple)
  (is (= [:apple] @basket)))

(deftest adding-two
  (swap! basket conj :pear :plum)
  (is (= [:pear :plum] @basket)))

(defn with-empty-basket [run-test]
  (reset! basket [])
  (try
    (run-test)
    (finally
      (reset! basket []))))

(use-fixtures :each with-empty-basket)
