**Tools:** `str` joins values into one string. A function returns the value of its last expression.
`println` returns `nil`, so it can't be used for this.

```clojure
(str "tea" "pot")   ; => "teapot"
```

## Steps

1. Use `defn` with the name `greeting` and one parameter.
2. Build the string with `str`: the text `"Hello, "`, then the name, then `"!"`.
3. Make that `str` call the last (here, only) expression of the body.
