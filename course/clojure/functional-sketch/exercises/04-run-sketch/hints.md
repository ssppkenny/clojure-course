**Tools:** destructuring `{:keys [setup update draw]}`, `iterate`, `take`, `mapv`.

```clojure
(take 4 (iterate #(* 2 %) 1))            ; => (1 2 4 8)
(mapv str (take 3 (iterate inc 0)))      ; => ["0" "1" "2"]
```

## Steps

1. The states: `(iterate update (setup))`; they go on for ever, so `take n`.
2. `(mapv draw states)`.
