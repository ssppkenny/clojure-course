Write `first-long`. It takes `words`, a **sequence of strings** (it may be **endless**), and `n`, a number. It returns a **vector** of the first `n` words that have **more than 3 letters**, in the order they come.

The steps: `(filter f)` keeps the long words, and `(take n)` lets `n` items through and then tells the runner to **stop reading**. That is why this works on an endless source like `(cycle ["a" "abcd"])`. The **order in `comp` matters**: you must filter first and take afterwards (take the first `n` *long* words, not the first `n` words).

```clojure example
(first-long ["abc" "four" "five" "ok" "sixsix"] 2)
; => ["four" "five"]

(first-long (cycle ["a" "abcd" "xyz" "hello"]) 3)
; => ["abcd" "hello" "abcd"]

(into [] (take 3) (range))
; => [0 1 2]
```
