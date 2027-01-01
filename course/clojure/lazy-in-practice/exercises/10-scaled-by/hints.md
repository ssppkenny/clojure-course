**Tools:** `binding`, `mapv`.

```clojure
(binding [*scale* 5] (mapv #(* % *scale*) [1 2]))        ; => [5 10]
(vec (binding [*scale* 5] (map #(* % *scale*) [1 2])))   ; => [1 2]   the bug
```

## Steps

1. Keep the `binding`, with the same var and value.
2. Replace `map` by `mapv` in its body, so that the multiplication happens before the `binding` ends.
