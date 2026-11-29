**Tools:** a `let` can compute values once, and a `fn` inside its body can use them whenever it is called later: a
closure.

```clojure
(defn adder-for [table k]
  (let [n (table k)]
    (fn [x] (+ x n))))
((adder-for {:a 10} :a) 5)    ; => 15
```

## Steps

1. Define the function with its two parameters.
2. Open a `let` that binds `rate` to `(tax-rates region)`.
3. The body of the `let` is a `fn` of one parameter, `price`.
4. Inside the `fn` compute `(* price (+ 1 rate))`.
