**Tools:** `(repeat n x)` makes `n` copies, `comp` joins functions, and `apply` spreads a collection into arguments.

```clojure
((comp inc inc inc) 0)      ; => 3
(apply comp (repeat 3 inc)) ; the same function
```

## Steps

1. Make `n` copies of `f` with `(repeat n f)`.
2. Join them with `(apply comp ...)`.
