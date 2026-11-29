**Tools:** `case` compares one value against constants. The last, unpaired expression is the default. The constants
are **not evaluated**: write them as they are.

```clojure
(defn size-name [n]
  (case n
    1 "one"
    2 "two"
      "many"))
```

## Steps

1. Define `badge-colour` with one parameter.
2. Start a `case` on `level`.
3. Add the pairs `:gold` and its colour, `:silver` and its colour.
4. Finish with the default string, with no constant in front of it.
