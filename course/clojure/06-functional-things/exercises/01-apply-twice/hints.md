**Tools:** a function is a value, so it can be a parameter. Call it like any
other function, by putting it first in parentheses.

```clojure
(defn call-with-ten [f]
  (f 10))
(call-with-ten inc)    ; => 11
```

## Steps

1. Define `apply-twice` with two parameters: `f` and `x`.
2. Call `f` on `x`: `(f x)`.
3. Call `f` on that result: `(f (f x))`.
