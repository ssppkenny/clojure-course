Write `moving-average`. It takes `n` (the window size) and `xs` (a **sequence of numbers**). It returns a **vector** with the average of every window of `n` neighbours, as decimal numbers. The first window is items 0 to n-1, the next is 1 to n, and so on. If `xs` has fewer than `n` items there is no window: the result is `[]`. Note the order of the arguments: `n` comes first.

`(partition n 1 xs)` gives the windows: the `1` is the **step**, so each window starts one item after the last. Then turn each window into its average: the sum divided by `n`. Divide by `(double n)` to get a decimal.

```clojure example
(moving-average 3 [1 2 3 4 5])
; => [2.0 3.0 4.0]

(moving-average 5 [1 2])
; => []

(partition 3 1 [1 2 3 4 5])
; => ((1 2 3) (2 3 4) (3 4 5))
```
