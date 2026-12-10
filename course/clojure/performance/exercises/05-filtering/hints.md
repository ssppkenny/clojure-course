**Tools:** this is the shape of `map` as a transducer, from the lesson. For filtering, the two-argument arity decides
whether to call `rf` at all. If not, it returns `result` unchanged.

```clojure
(defn mapping [f]
  (fn [rf]
    (fn
      ([] (rf))
      ([result] (rf result))
      ([result x] (rf result (f x))))))
```

## Steps

1. Copy the shape of `mapping`.
2. Change the two-argument arity to `(if (pred x) (rf result x) result)`.
