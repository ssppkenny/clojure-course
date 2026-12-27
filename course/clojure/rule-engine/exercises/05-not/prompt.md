`match-pattern`, `fire-rule` and `run-rules` are defined, and `fire-rule` uses `match-patterns`. Write `match-patterns` **again**, so that it also understands a **negative pattern**: a vector `[:not pattern]` in the list of patterns says that **no fact may match** `pattern`. It takes a vector of patterns (maps, or `[:not map]` vectors), the facts and the starting bindings, and returns a vector of binding maps, as before.

Work pattern by pattern, as before. For a normal pattern (a map), do what you did in exercise 2. For a negative pattern `[:not p]`: keep each binding `b` that you have so far **only if** no fact matches `p` when the bindings `b` are used (`(match-patterns [p] facts b)` is empty). A negative pattern adds no new bindings.
Put the `[:not ...]` after the patterns that bind its variables.

```clojure example
(match-patterns [{:type :purchase :person :?p}
                 [:not {:type :membership :person :?p}]]
                [{:type :purchase :person "Ann"}
                 {:type :purchase :person "Bob"}
                 {:type :membership :person "Bob"}]
                {})
; => [{:?p "Ann"}]

(match-patterns [[:not {:type :alarm}]] [{:type :alarm}] {})
; => []

(match-patterns [[:not {:type :alarm}]] [{:type :ok}] {})
; => [{}]
```
