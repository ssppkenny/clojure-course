**Tools:** `assoc!` returns the updated transient, and that return value must be used, just like the result of `assoc`. It
usually returns the same object, which is why the bug only shows up for larger maps. `reduce` carries each return value on
to the next step.

```clojure
(persistent! (reduce (fn [t i] (assoc! t i (* i i))) (transient {}) (range 3)))   ; => {0 0, 1 1, 2 4}
```

## Steps

1. Try `(count (index-by-id (map (fn [i] {:id i}) (range 20))))`.
2. The `doseq` throws away the value of every `assoc!`.
3. Replace it with `reduce`: `(reduce (fn [t item] (assoc! t (:id item) item)) (transient {}) items)`, then `persistent!`.
