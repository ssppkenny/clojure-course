Write `batches`. It takes `n` (a number) and `xs` (a sequence), and returns a **vector of vectors**: the items of `xs` in groups of `n`. The last group may be shorter. Careful with the order of the arguments: `n` comes **first** here.

`partition-all` with one argument, `(partition-all n)`, is the step for this. (`partition-all` with two arguments, `(partition-all n xs)`, would be the normal sequence function.)

```clojure example
(batches 2 [1 2 3 4 5])
; => [[1 2] [3 4] [5]]

(batches 3 [])
; => []

(into [] (partition-all 3) (range 7))
; => [[0 1 2] [3 4 5] [6]]
```
