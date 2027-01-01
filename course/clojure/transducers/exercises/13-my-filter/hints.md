**Tools:** `fn` with several arities, `if`, `rf`.

```clojure
(if (even? 4) :pass :drop)         ; => :pass
```

## Steps

1. `(defn my-filter [pred] (fn [rf] (fn ...)))`.
2. Arities one and zero are the same as in `my-map`.
3. The two-argument arity: `(if (pred x) (rf result x) result)`.
