**Tools:** `into`, `map` (with one argument).

```clojure
(into [] (map inc) [1 2 3])        ; => [2 3 4]      to, step, from
(into #{} (map inc) [1 2 3])       ; => #{2 3 4}     a set instead of a vector
#(* % %)                           ; a function that squares its argument
```

## Steps

1. The step: `(map #(* % %))`. Note that there is no collection in it.
2. Put it in the middle: `(into [] step xs)`.
