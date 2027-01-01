**Tools:** `into`, `comp`, `filter`, `take`, `count`.

```clojure
(into [] (comp (filter even?) (take 2)) (range))   ; => [0 2]      the source is endless
(count "abcd")                                     ; => 4
(into [] (comp (take 2) (filter even?)) (range))   ; => [0]        wrong order: takes first, filters after
```

## Steps

1. The test for one word: `#(> (count %) 3)`.
2. The steps: `(comp (filter test) (take n))`.
3. `(into [] steps words)`.
