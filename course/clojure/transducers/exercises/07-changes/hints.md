**Tools:** `into`, `comp`, `remove`, `nil?`, `dedupe`.

```clojure
(into [] (dedupe) [1 1 2 1])                       ; => [1 2 1]
(into [] (remove nil?) [1 nil 2])                  ; => [1 2]
(into [] (comp (remove nil?) (dedupe)) [1 nil 1])  ; => [1]       nil is removed first, then the repeat
```

## Steps

1. `(comp (remove nil?) (dedupe))`.
2. `(into [] steps readings)`.
