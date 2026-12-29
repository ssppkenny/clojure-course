**Tools:** `update-vals`, `Math/round`, `fn`.

```clojure
(update-vals {:a 1 :b 2} inc)            ; => {:a 2, :b 3}
(update-vals {:a 1 :b 2} #(* 10 %))      ; => {:a 10, :b 20}
(Math/round (* 100.0 1.1))               ; => 110     round fixes 110.00000000000001
```

## Steps

1. Write the function for one price: dollars in, cents out. `(fn [p] (Math/round (* 100.0 p)))`.
2. Give it to `update-vals` after the map: `(update-vals prices that-function)`.
