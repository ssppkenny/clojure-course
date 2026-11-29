**Tools:** `fn` makes a function without a name. A function made inside another function remembers the parameters
around it: that is a **closure**.

```clojure
(defn adder [n]
  (fn [x] (+ x n)))
((adder 10) 5)    ; => 15
```

## Steps

1. Define `at-least-f` with one parameter, `min-score`.
2. Its body is a `fn` taking one parameter, `player`.
3. Inside, use `when` with `(>= (:score player) min-score)`, and return `player`.
4. Don't wrap the `fn` in extra parentheses: you want to return it, not call it.
