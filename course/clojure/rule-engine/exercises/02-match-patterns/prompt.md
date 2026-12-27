`match-pattern` is defined (exercise 1). Write `match-patterns`. It takes a **vector of patterns**, a collection of **facts** (maps) and the starting **bindings** (a map), and returns a **vector of binding maps**: one for every way to match **all** the patterns together, each pattern with some fact. The same variable in two patterns must have the same value (that is what makes it a **join**).

Work pattern by pattern. At the start you have one result: the starting bindings. For each pattern, every binding you have so far is tried against every fact with `match-pattern`; the ones that match, with their new bindings, are the results for the next pattern. If nothing matches, the result is `[]`. With no patterns, the result is a vector with the starting bindings only.

```clojure example
(match-patterns [{:type :purchase :person :?p :items :?n}]
                [{:type :purchase :person "Ann" :items 12}
                 {:type :membership :person "Bob"}
                 {:type :purchase :person "Eve" :items 11}]
                {})
; => [{:?p "Ann", :?n 12} {:?p "Eve", :?n 11}]

(match-patterns [{:type :purchase :person :?p}
                 {:type :membership :person :?p :since :?y}]
                [{:type :purchase :person "Ann"}
                 {:type :purchase :person "Bob"}
                 {:type :membership :person "Bob" :since 2015}]
                {})
; => [{:?p "Bob", :?y 2015}]

(match-patterns [{:type :nope}] [{:type :purchase}] {})
; => []

(match-patterns [] [{:type :purchase}] {:?q 1})
; => [{:?q 1}]
```
