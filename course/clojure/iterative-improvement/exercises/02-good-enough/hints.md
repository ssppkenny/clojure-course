**Tools:** `abs` gives the size of a number without its sign, and `<` compares.

```clojure
(abs -3)    ; => 3
```

## Steps

1. Square the guess with `(* guess guess)`.
2. Subtract `x`, take `abs`, and compare with `0.001`.
