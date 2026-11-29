**Tools:** an atom can live inside a function, hidden in a closure. `(find @cache args)` returns the
map entry for `args`, or `nil`, and `(val entry)` takes its value. `(apply f args)` calls `f` with a
collection of arguments, and `(swap! cache assoc args result)` adds an entry. `[& args]` collects all
the arguments.

```clojure
(defn counter-fn []
  (let [n (atom 0)]
    (fn [] (swap! n inc))))
```

## Steps

1. `my-memoize` takes `f`. In a `let`, make the cache: `cache (atom {})`.
2. Return `(fn [& args] ...)`.
3. Look in the cache with `(find @cache args)`. If there is an entry, return its `val`.
4. Otherwise compute `(apply f args)`, `swap!` it into the cache with `assoc`, and return it.
