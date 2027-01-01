Write `count-where`, **without** using `count`. It takes `pred` (a function that returns true or false) and `xs` (a sequence). It returns **how many** items of `xs` make `pred` true.

Use `transduce`, with one step, `(filter pred)`, and **your own reducing function**. A reducing function takes the **result so far** and the **next item**, and returns the new result. Here the result is a number: add 1 and ignore the item. `transduce` also calls the reducing function with one argument at the end, so wrap your function in `completing`. The starting result is `0`.

```clojure example
(count-where even? [1 2 3 4 5])
; => 2

(count-where neg? [1 2 3])
; => 0

((completing (fn [n _] (inc n))) 5 :anything)
; => 6
```
