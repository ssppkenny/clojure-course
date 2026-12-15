`make-sum` and `make-product` are already defined. Write `deriv`, which takes an expression and a variable, and returns the
derivative of the expression with respect to the variable. Expressions are numbers, symbols, `(+ a b)` and `(* a b)`.
The rules: a number gives 0; a symbol gives 1 if it is the variable, else 0; a sum gives the sum of the derivatives; and
`(* a b)` gives `(+ (* a (deriv b)) (* (deriv a) b))`.
