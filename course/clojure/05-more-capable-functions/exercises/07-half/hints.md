**Tools:** a map placed right after the parameter vector, with a `:pre` key whose value is a vector of expressions.
Each must be truthy, or the call throws an `AssertionError`.

```clojure
(defn third [n]
  {:pre [(number? n) (zero? (mod n 3))]}
  (/ n 3))
```

## Steps

1. Define `half` with one parameter, `n`.
2. Right after `[n]`, add `{:pre [...]}`.
3. The vector holds two expressions: `(number? n)` and `(even? n)`.
4. The body is `(/ n 2)`.
