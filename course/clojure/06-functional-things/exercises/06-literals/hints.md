**Tools:** `#(...)` is a function literal. `%` (or `%1`) is the first argument,
`%2` the second, and so on. The number of arguments is the highest number used.

```clojure
(def square #(* % %))
(def subtract #(- %1 %2))
```

## Steps

1. `double-it` is `(def double-it #(* 2 %))`, or with `% 2` swapped around.
2. `add3` is `def` of a literal whose body is `(+ %1 %2 %3)`.
