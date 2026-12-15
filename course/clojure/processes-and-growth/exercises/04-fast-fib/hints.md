**Tools:** `(memoize f)` returns a function that remembers its results. Define the memoized function with `def`, so it can
call itself by name.

```clojure
(def slow-square (memoize (fn [x] (* x x))))
```

## Steps

1. Use `(def fast-fib (memoize (fn [n] ...)))`.
2. In the body, the two recursive calls are calls to `fast-fib`.
