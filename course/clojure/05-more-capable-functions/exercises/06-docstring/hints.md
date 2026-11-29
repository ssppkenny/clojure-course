**Tools:** the docstring is a string placed **between the function name and the parameter vector**.
`(meta (var midpoint))` is the map of information attached to the function, and its `:doc` entry is the docstring.

```clojure
(defn double-it
  "Return twice n."
  [n]
  (* 2 n))
```

## Steps

1. Keep the function exactly as it is.
2. Add the string after the name `midpoint` and before `[a b]`.
3. Check the text: `Return the point halfway between a and b.`, with the final period.
