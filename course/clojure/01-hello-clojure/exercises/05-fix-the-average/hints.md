**Tools:** with a single argument, `/` does not divide: `(/ 4)` gives the
reciprocal, `1/4`. Which parentheses close which calls decides what the
arguments of each function are.

```clojure
(/ (+ 1 2) 3.0)   ; => 1.0   (divide the sum by 3.0)
(/ (+ 1 2 3.0))   ; => 0.1666... (only ONE argument to /)
```

## Steps

1. Run `(average-of-three 1 2 3)` and look at the result. It is far from `2.0`.
2. Count the arguments given to `/`. How many does it get?
3. The `+` should add only `a`, `b` and `c`. Close its parenthesis right after `c`.
4. The `3.0` then becomes the second argument of `/`: the divisor.
