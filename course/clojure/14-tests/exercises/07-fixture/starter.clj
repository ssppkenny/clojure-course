(def basket (atom []))

(deftest adding-one
  (swap! basket conj :apple)
  (is (= [:apple] @basket)))

(deftest adding-two
  (swap! basket conj :pear :plum)
  (is (= [:pear :plum] @basket)))

;; your code: the fixture, and use-fixtures
