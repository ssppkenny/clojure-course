**Tools:** a map is a function of its key: `(operations '+)` gives the function `+`. A symbol can look itself up in `env`.

```clojure
({'a 1} 'a)    ; => 1
((get {'+ +} '+) 1 2)    ; => 3
```

## Steps

1. A number is its own value.
2. A symbol: look it up with `(env expr)`.
3. Otherwise destructure `[op a b]`, evaluate `a` and `b`, and call `(operations op)` on the results.
