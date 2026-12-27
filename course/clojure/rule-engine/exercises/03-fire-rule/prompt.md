`match-patterns` is defined (exercise 2). A **rule** is a map with three keys: `:given` (a vector of patterns), `:where` (a function of the bindings that returns true or false; this key is **optional**) and `:then` (a function that takes the bindings and returns a **vector of new facts**). Two rules are defined for the examples:

```clojure
(def vip-by-items
  {:name :vip-by-items
   :given [{:type :purchase :person :?p :items :?n}]
   :where (fn [b] (> (:?n b) 10))
   :then  (fn [b] [{:type :vip :person (:?p b)}])})

(def invite
  {:name :invite
   :given [{:type :vip :person :?p}]
   :then  (fn [b] [{:type :invitation :person (:?p b)}])})
```

Write `fire-rule`. It takes **a rule** and a **collection of facts** and returns a **vector of the new facts** that the rule gives: find all the bindings of `:given` (starting from `{}`), keep the ones that pass `:where` (if there is no `:where`, keep all), call `:then` on each one and put the facts together.
Then leave out the facts that appear more than once, and the facts that are **already** in `facts`. The new facts stay in the order in which they were found.

```clojure example
(fire-rule vip-by-items [{:type :purchase :person "Ann" :items 12}
                         {:type :purchase :person "Bob" :items 3}])
; => [{:type :vip, :person "Ann"}]

(fire-rule invite [{:type :vip :person "Ann"} {:type :vip :person "Bob"} {:type :invitation :person "Ann"}])
; => [{:type :invitation, :person "Bob"}]

(fire-rule vip-by-items [{:type :purchase :person "Ann" :items 12}
                         {:type :purchase :person "Ann" :items 30}])
; => [{:type :vip, :person "Ann"}]

(fire-rule vip-by-items [])
; => []
```
