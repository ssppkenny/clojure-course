Write `tally-by`. It takes `f` (a function) and `xs` (a sequence). It returns a **map** from each different value of `(f item)` to **how many** items gave it. `(tally-by count ["cat" "dog" "horse"])` is `{3 2, 5 1}`: two words have 3 letters, one has 5.

There is no step for counting, so you write a **reducing function**: it takes the map so far and the **key** of the next item, and returns the map with that key's count raised by one (`update` with `(fnil inc 0)`). The step `(map f)` turns each item into its key before that. Wrap the function in `completing`, and start from `{}`.

```clojure example
(tally-by count ["cat" "dog" "horse"])
; => {3 2, 5 1}

(tally-by :state [{:state :paid} {:state :open} {:state :paid}])
; => {:paid 2, :open 1}

(tally-by count [])
; => {}
```
