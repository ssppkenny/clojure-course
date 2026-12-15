**Tools:** follow the same shape as `fib`, but instead of adding the answers, add the number of calls, plus one for the
call itself.

```clojure
(+ 1 3 5)    ; => 9
```

## Steps

1. If `n` is below 2, there is just 1 call.
2. Otherwise it is 1, plus the calls for `(- n 1)`, plus the calls for `(- n 2)`.
