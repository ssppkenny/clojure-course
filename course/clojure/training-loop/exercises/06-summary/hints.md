**Tools:** `peek`, `cond`, `=`, destructuring.

```clojure
(cond false :a (= 1.0 1.0) :b :else :c)      ; => :b
(peek [0.5 1.0])                             ; => 1.0
```

## Steps

1. `acc` is `(peek history)`.
2. `status`: `(cond running? :training (= acc 1.0) :converged :else :stopped)`.
3. Return the map.
