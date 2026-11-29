**Tools:** names bound by `let` only exist inside the `let`, that is, between its opening parenthesis and the matching
closing one. Look at where each parenthesis closes.

```clojure
(let [x 1]) ; the let ends here, with an empty body
(let [x 1]
  (+ x 1))  ; x is visible in the body
```

## Steps

1. Run the code and read the error message.
2. The `let` closes right after its binding vector, so it has no body.
3. Move the closing parenthesis of the `let` to the end of the `str` expression, so that the `str` is inside the body.
