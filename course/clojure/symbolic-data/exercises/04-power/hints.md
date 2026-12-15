**Tools:** one more clause in the `case`: `**`. For `(** u n)` the pieces are `a` = `u` and `b` = `n`.

```clojure
(dec 3)    ; => 2
```

## Steps

1. Add a clause for `**` inside the `case`.
2. The clause is `(make-product (make-product b (make-exp a (dec b))) (deriv a var))`.
