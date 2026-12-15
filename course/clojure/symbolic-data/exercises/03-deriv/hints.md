**Tools:** `cond`, `number?`, `symbol?`, destructuring `[op a b]`, `case` on the operator, and the two `make-` functions.

```clojure
(let [[op a b] '(+ x 3)] [op a b])    ; => [+ x 3]
(case '* + :plus * :times)            ; => :times
```

## Steps

1. A number: return 0.
2. A symbol: return 1 if it equals `var`, else 0.
3. Otherwise destructure `[op a b]` and use `case`.
4. For `+`: `(make-sum (deriv a var) (deriv b var))`.
5. For `*`: `(make-sum (make-product a (deriv b var)) (make-product (deriv a var) b))`.
