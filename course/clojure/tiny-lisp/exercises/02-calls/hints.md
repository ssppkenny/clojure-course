**Tools:** `seq?` tests for a list. `(map #(evaluate % env) expr)` evaluates every item, destructuring `[f & args]` splits
the function from the arguments, and `apply` calls it.

```clojure
(let [[f & args] [+ 1 2]] (apply f args))    ; => 3
```

## Steps

1. Add a case before `:else`: `(seq? expr)`.
2. Evaluate every item of the list with `map`.
3. Split with `[f & args]` and return `(apply f args)`.
