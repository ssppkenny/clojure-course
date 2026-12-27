The whole engine is defined: `match-patterns` (with `:not`), `fire-rule` and `run-rules`. Now use it. Write `rules`: a **vector of three rules** (maps, as in exercise 3) for the shop policy. The facts are `{:type :purchase :person name :items n}` and `{:type :membership :person name :level :gold :since year}`. New facts are `{:type :vip :person name}` and `{:type :invitation :person name}`.

1. **`:vip-by-items`**: a person with a purchase of **more than 10** items is a VIP.
2. **`:vip-by-membership`**: a person with a **gold** membership **since before 2018** (a year smaller than 2018) is a VIP. A `:level` that is not `:gold` does not count.
3. **`:invite`**: every VIP gets an invitation. This rule uses the result of the other two: it is the chaining.

Each rule is a map with `:name`, `:given`, `:then`, and `:where` where it is needed. `invited` is defined: it takes a set of facts and returns the **sorted vector of the names** of the people who have an invitation.

```clojure example
(invited (run-rules rules [{:type :purchase :person "Ann" :items 12}
                           {:type :purchase :person "Bob" :items 3}
                           {:type :membership :person "Bob" :level :gold :since 2015}
                           {:type :membership :person "Cy" :level :gold :since 2020}]))
; => ["Ann" "Bob"]

(invited (run-rules rules [{:type :purchase :person "Fay" :items 10}]))
; => []
```
