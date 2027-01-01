Write `squares`. It takes `xs`, a **sequence of numbers**, and returns a **vector** with the square of each number.

Do it with a **transducer**: `(map f)` with only one argument (no collection) is a step. Run it with `into`, whose three arguments are, in order: **where the results go** (`[]`, an empty vector), **the step**, and **where the items come from** (`xs`).

```clojure example
(squares [1 2 3])
; => [1 4 9]

(squares (range 4))
; => [0 1 4 9]

(into [] (map inc) [1 2 3])
; => [2 3 4]
```
