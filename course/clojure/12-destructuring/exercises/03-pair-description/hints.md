**Tools:** destructuring works in the parameter vector of `defn`: put the template where the parameter name would go.
`str` joins values.

```clojure
(defn sum-pair [[a b]]
  (+ a b))
(sum-pair [3 4])     ; => 7
```

## Steps

1. Write the parameter list as `[[a b]]`: a vector inside a vector.
2. The body is a `str` call with the text pieces and the two names.
