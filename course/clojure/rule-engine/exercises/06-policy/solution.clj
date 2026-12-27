(def rules
  [{:name :vip-by-items
    :given [{:type :purchase :person :?p :items :?n}]
    :where (fn [b] (> (:?n b) 10))
    :then (fn [b] [{:type :vip :person (:?p b)}])}
   {:name :vip-by-membership
    :given [{:type :membership :person :?p :level :gold :since :?y}]
    :where (fn [b] (< (:?y b) 2018))
    :then (fn [b] [{:type :vip :person (:?p b)}])}
   {:name :invite
    :given [{:type :vip :person :?p}]
    :then (fn [b] [{:type :invitation :person (:?p b)}])}])
