**Tools:** a macro works on code at compile time and cannot be passed around as a value. A function can. `map?`, `set?` and
`string?` ask about the type of a value, and `cond` picks the first branch that matches.

```clojure
(defn kind [x]
  (cond
    (keyword? x) :key
    :else :other))
(map kind [:a 1])           ; => (:key :other)
```

## Steps

1. Change `defmacro` to `defn`.
2. Drop the syntax quote, the `let` and the `v#` name: the argument is a value now, not code.
3. Keep the `cond` with the four cases, testing `x` directly.
