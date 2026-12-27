**Tools:** the rule shape `{:name .. :given [patterns] :where (fn [b] ..) :then (fn [b] [facts])}`, variables such as `:?p`, `(:?p b)` to read a binding, `>`, `<`.

```clojure
(> (:?n {:?n 12}) 10)                  ; => true
(< (:?y {:?y 2020}) 2018)              ; => false
```

## Steps

1. `vip-by-items`: the pattern `{:type :purchase :person :?p :items :?n}`, the test `(fn [b] (> (:?n b) 10))`, and the new fact `{:type :vip :person (:?p b)}`.
2. `vip-by-membership`: the pattern `{:type :membership :person :?p :level :gold :since :?y}` (the constant `:level :gold` already keeps the gold members only), the test `(< (:?y b) 2018)`, and the same new fact.
3. `invite`: the pattern `{:type :vip :person :?p}`, no test, and the new fact `{:type :invitation :person (:?p b)}`.
