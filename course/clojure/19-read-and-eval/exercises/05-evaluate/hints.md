**Tools:** `(map evaluate items)` evaluates each item with your own `evaluate` (they call each other: that is recursion).
`(apply f args)` calls `f` with a collection of arguments. Destructuring `[f & args]` takes the evaluated list apart.

```clojure
(let [[f & args] [inc 41]]
  (apply f args))               ; => 42
```

## Steps

1. `evaluate-items`: `(map evaluate items)`.
2. `evaluate-call`: first evaluate all the items with `evaluate-items`, in a `let` with the pattern `[f & args]`.
3. Then `(apply f args)`.
