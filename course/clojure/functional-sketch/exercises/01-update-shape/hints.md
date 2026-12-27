**Tools:** `mod`, `assoc`, destructuring `{:keys [x y dx dy]}`.

```clojure
(mod 105 100)         ; => 5
(mod -5 100)          ; => 95
```

## Steps

1. Take `x y dx dy` from the shape, and keep the whole map with `:as s`.
2. `(assoc s :x (mod (+ x dx) 100) :y (mod (+ y dy) 100))`.
