**Tools:** `defn` with several parameter lists, each in its own parentheses, followed by its body. One arity can call
another by the function's name.

```clojure
(defn area
  ([side] (area side side))
  ([width height] (* width height)))
```

## Steps

1. Write `(defn sale-price` and then two arities, each as `([params] body)`.
2. The two-argument arity does the work: `(* price (- 1 discount))`.
3. The one-argument arity calls `sale-price` with the default discount `0.1`.
