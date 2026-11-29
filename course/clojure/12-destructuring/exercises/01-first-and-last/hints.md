**Tools:** a vector of symbols on the left of a `let` binding is a template for the sequence on the right. `_` is the
convention for a value you ignore.

```clojure
(let [[a _ c] [1 2 3]]
  [a c])                   ; => [1 3]
```

## Steps

1. Define `first-and-last` with one parameter, `items`.
2. Open a `let` with the template `[head _ _ tail]` and `items` after it.
3. The body is the vector `[head tail]`.
