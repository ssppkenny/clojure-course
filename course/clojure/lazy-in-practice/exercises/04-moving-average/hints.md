**Tools:** `partition`, `mapv`, `reduce`, `double`.

```clojure
(partition 2 1 [1 2 3])             ; => ((1 2) (2 3))
(reduce + [2 3 4])                  ; => 9
(/ 9 (double 3))                    ; => 3.0
```

## Steps

1. The windows: `(partition n 1 xs)`.
2. The average of one window `w`: `(/ (reduce + w) (double n))`.
3. `(mapv average windows)`.
