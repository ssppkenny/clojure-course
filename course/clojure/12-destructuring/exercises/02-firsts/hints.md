**Tools:** the template can nest, mirroring the data. `[[a] [b]]` matches a vector of two vectors and binds the first item
of each.

```clojure
(let [[[a] [b]] [[1 2] [3 4]]]
  [a b])                         ; => [1 3]
```

## Steps

1. Define `firsts` with one parameter, `pairs`.
2. Open a `let` with the template `[[left] [right]]` bound to `pairs`.
3. Return `[left right]` (use any names you like).
