Write `(run-chain chain ctx)`. `chain` is a vector of **interceptors**: maps that may have an `:enter` and a `:leave` function, each taking a context map and returning a new context map. (A map can have only one of them.)

The runner goes **down** the vector, calling every `:enter` in order, and then **back up**, calling every `:leave` in **reverse** order. It threads the context through all of them and returns the final one. That is what a call stack does when functions call functions, but here you can see it, print it and change it.

```clojure example
(run-chain [{:enter #(update % :n inc)}
            {:enter #(update % :n * 10)
             :leave #(update % :n - 1)}
            {:leave #(update % :n * 2)}]
           {:n 1})
; => {:n 39}
```
Going down: 1, plus 1 is 2, times 10 is 20. Going back up, the third interceptor leaves first: times 2 is 40, and then the second: minus 1 is 39.
