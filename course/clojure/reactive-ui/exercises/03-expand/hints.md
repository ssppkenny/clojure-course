**Tools:** `cond`, `fn?`, `vector?`, `seq?`, `apply`, `mapcat` as a transducer, destructuring `[tag & more]`, `map?`.

```clojure
(fn? inc)                                   ; => true
(fn? :a)                                    ; => false (a keyword can be called, but is not a function object)
(apply (fn [a b] [a b]) [1 2])              ; => [1 2]
(seq? (for [x [1 2]] x))                    ; => true
(into [:ul] (mapcat (fn [c] [c c])) [1 2])  ; => [:ul 1 1 2 2]
```

## Steps

1. First case: `(and (vector? x) (fn? (first x)))` gives `(expand (apply (first x) (rest x)))`.
2. Second case: any vector. Split it with `[tag & more]`. `attrs` is `[(first more)]` if `(map? (first more))`, else nil. The children are the rest of `more` (or all of it).
3. Build `(into (into [tag] attrs) (mapcat expand-child) children)`; `expand-child` returns `(map expand c)` when `(seq? c)`, and `[(expand c)]` otherwise.
4. Last case: `:else x`.
