Write `days-to-reach`. It takes `goal` (a number) and `daily`, a **sequence of non-negative numbers** (what was collected on day 1, day 2, ...), which may be **endless**. It returns the **day number, counting from 1**, on which the total collected so far first reaches **at least `goal`**. If it never does (a finite `daily`), return `nil`.

Combine three lazy pieces: `(reductions + 0 daily)` gives the totals, starting with `0` before day 1; `rest` drops that `0`, so item number `i` (from 0) is the total after day `i + 1`. `keep-indexed` calls `(f index total)` and keeps the non-nil results: return `(inc index)` when the total reaches the goal, and `nil` otherwise. `first` takes the first one, and stops, so an endless `daily` is fine.

```clojure example
(days-to-reach 10 [4 4 4])
; => 3

(days-to-reach 30 (repeat 7))
; => 5

(days-to-reach 100 [4 4 4])
; => nil

(keep-indexed (fn [i x] (when (even? x) [i x])) [1 2 3 4])
; => ([1 2] [3 4])
```
