Write `safe-inverses`. It takes `xs`, a **vector of numbers**, and returns a **vector** of `(/ 1 x)` for each `x`. But `(/ 1 0)` throws an `ArithmeticException`. For a zero, the result must be the keyword `:div-by-zero`, and the other items must still be computed.

Remember: an error inside `map` is thrown **when the item is read**, so a `try` around a `map` catches nothing. Put the `try` **inside the function** you give to `mapv`, around the division, and catch `ArithmeticException`.

```clojure example
(safe-inverses [1 2 0])
; => [1 1/2 :div-by-zero]

(safe-inverses [])
; => []

(try (/ 1 0) (catch ArithmeticException e :oops))
; => :oops
```
