**Tools:** `mapv`, `try`, `catch`, `ArithmeticException`, `fn`.

```clojure
(try (/ 1 0) (catch ArithmeticException e :oops))     ; => :oops
(try (/ 1 4) (catch ArithmeticException e :oops))     ; => 1/4
(mapv (fn [x] (try (inc x) (catch Exception e :bad))) [1 2])   ; => [2 3]
```

## Steps

1. The function for one item: `(fn [x] (try (/ 1 x) (catch ArithmeticException e :div-by-zero)))`.
2. `(mapv that-function xs)`: `mapv` makes the vector right away, so all the work is done here.
