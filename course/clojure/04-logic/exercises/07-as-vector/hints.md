**Tools:** `if` is an expression: its value can be the result of a function. `vector?` asks whether something is a
vector. `[x]` makes a one-item vector.

```clojure
(if (string? x) x (str x))
```

## Steps

1. Define `as-vector` with one parameter.
2. The condition is `(vector? x)`.
3. The "then" leg is `x` itself, the "else" leg is `[x]`.
