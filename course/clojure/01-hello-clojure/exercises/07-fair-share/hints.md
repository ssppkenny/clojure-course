**Tools:** dividing whole numbers with `/` gives an exact ratio. `double` turns a number into a floating-point number, which
is only an approximation.

```clojure
(/ 10 4)              ; => 5/2
(+ 0.1 0.1 0.1)       ; => 0.30000000000000004
```

## Steps

1. Remove the `double` call.
2. Divide the two whole numbers with `/` directly.
