**Tools:** `fn` with several arities, `rf`.

```clojure
(fn
  ([] :no-args)
  ([a] :one-arg)
  ([a b] :two-args))               ; one function that handles three numbers of arguments
```

## Steps

1. `(defn my-map [f] (fn [rf] ...))`.
2. Inside, the function with three arities: `([] (rf))`, `([result] (rf result))`, `([result x] (rf result (f x)))`.
