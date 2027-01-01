**Tools:** `transduce`, `comp`, `running-sum` (defined), `take-while`, `completing`.

```clojure
(into [] (comp (running-sum) (take-while #(<= % 10))) [1 2 3 4 5])   ; => [1 3 6 10]
```

## Steps

1. The steps: `(comp (running-sum) (take-while #(<= % limit)))`.
2. The counting function: `(completing (fn [n _] (inc n)))`.
3. `(transduce steps counting-function 0 xs)`.
