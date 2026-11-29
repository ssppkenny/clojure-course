**Tools:** `cond` takes predicate/value pairs and returns the value of the first pair whose predicate is truthy.
`:else` is a keyword, so it is always truthy: it makes a good last predicate.

```clojure
(defn size [n]
  (cond
    (< n 10) :small
    (< n 100) :medium
    :else :large))
```

## Steps

1. Define the function with its two parameters.
2. First pair: `member?` and `0.0`.
3. Then `(< hours 2.0)` and `3.0`, then `(< hours 5.0)` and `8.0`.
4. Finish with `:else` and `(* 2.5 hours)`, so long stays don't get `nil`.
