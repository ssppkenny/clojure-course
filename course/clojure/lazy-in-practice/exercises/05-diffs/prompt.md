Write `diffs`. It takes `xs`, a **sequence of numbers**, and returns a **vector** of the **differences between neighbours**: each item minus the item before it. `[1 4 9 16]` gives `[3 5 7]` (4-1, 9-4, 16-9). With fewer than two items the result is `[]`.

Here is a trick: `(rest xs)` is `xs` shifted by one. `map` with **two collections** calls the function with one item from each, and stops when the shorter one ends. So `(map f (rest xs) xs)` calls `(f second first)`, `(f third second)`, and so on. The order of the arguments to `-` matters: later item first.

```clojure example
(diffs [1 4 9 16])
; => [3 5 7]

(diffs [5])
; => []

(map vector [1 2 3] [:a :b])
; => ([1 :a] [2 :b])
```
