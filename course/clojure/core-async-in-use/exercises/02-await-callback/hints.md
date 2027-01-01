**Tools:** `promise`, `deliver`, `deref` with a timeout.

```clojure
(def p (promise))
(deliver p 5)
(deref p 100 :none)        ; => 5      a value is there
(deref (promise) 10 :none) ; => :none  nothing after 10 ms
```

## Steps

1. Make a promise.
2. Call `(f ...)`, handing it a function that delivers its argument to the promise: `#(deliver p %)`.
3. Return `(deref p ms :timed-out)`.
