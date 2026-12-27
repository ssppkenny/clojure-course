`fire-rule` is defined (exercise 3). Write `run-rules`. It takes a **vector of rules** and a collection of **facts** and returns a **set of facts**: all the facts, and all the facts that follow from them. It works in rounds: in each round, every rule is fired against the current facts; the new facts are added to the set. When a round gives **no** new facts, stop and return the set. A fact that one rule gives can make another rule fire in the next round: that is the **chaining**.

These rules are defined for the examples (together with `vip-by-items` and `invite` from the last exercise):

```clojure
(def a->b {:given [{:type :a :n :?n}] :then (fn [b] [{:type :b :n (:?n b)}])})
(def b->c {:given [{:type :b :n :?n}] :then (fn [b] [{:type :c :n (:?n b)}])})
```

```clojure example
(run-rules [a->b b->c] [{:type :a :n 1}])
; => #{{:type :c, :n 1} {:type :a, :n 1} {:type :b, :n 1}}

(run-rules [b->c a->b] [{:type :a :n 1}])
; => #{{:type :c, :n 1} {:type :a, :n 1} {:type :b, :n 1}}

(run-rules [vip-by-items invite] [{:type :purchase :person "Ann" :items 12}])
; => #{{:type :purchase, :person "Ann", :items 12}
;      {:type :vip, :person "Ann"}
;      {:type :invitation, :person "Ann"}}

(run-rules [] [{:type :a :n 1}])
; => #{{:type :a, :n 1}}
```
