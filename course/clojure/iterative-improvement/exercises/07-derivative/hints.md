**Tools:** a `let` can hold `dx`, and `fn` returns the new function.

```clojure
(let [dx 1e-5] (+ 1 dx))    ; => 1.00001
```

## Steps

1. Define `dx` as `1e-5` in a `let`.
2. Return `(fn [x] ...)`.
3. Inside, subtract `(f x)` from `(f (+ x dx))` and divide by `dx`.
