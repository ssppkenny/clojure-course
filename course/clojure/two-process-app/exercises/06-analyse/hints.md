**Tools:** `reduce` with `map`, `let`, `if`, `conj`, `count`, `subvec`, `assoc`, `update`.

```clojure
(reduce + (map #(* % %) [1 2 2]))           ; => 9
(subvec [1 2 3 4 5 6] 1)                    ; => [2 3 4 5 6]
```

## Steps

1. `energy` is `(reduce + (map #(* % %) spectrum))`.
2. `beat` is `(beat? (:history state) energy)`.
3. `h` is `(conj (:history state) energy)`; if `(count h)` is more than 5, cut it with `(subvec h (- (count h) 5))`.
4. Return `{:history h :beats (if beat (inc (:beats state)) (:beats state)) :beat? beat}`.
