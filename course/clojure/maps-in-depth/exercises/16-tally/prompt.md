Write `tally`, **without** using `frequencies`. It takes `items`, a sequence of anything (words, keywords, characters), and returns a **map** from each different item to the **number of times** it occurs.

The standard shape: `reduce` with a map as the starting value. For each item, add 1 to its count, where a missing count is 0:

`(reduce (fn [counts item] ...) {} items)`

Inside, `update` with `(fnil inc 0)` does the work. The `reduce` function takes the **result so far first** and the **next item second**.

```clojure example
(tally ["to" "be" "or" "not" "to" "be"])
; => {"to" 2, "be" 2, "or" 1, "not" 1}

(tally [:a :a :a])
; => {:a 3}

(tally [])
; => {}

(update {"to" 1} "to" (fnil inc 0))
; => {"to" 2}
```
