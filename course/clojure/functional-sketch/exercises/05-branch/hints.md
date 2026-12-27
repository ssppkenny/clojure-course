**Tools:** `Math/cos`, `Math/sin`, `into`, `concat`, `let`, recursion.

```clojure
(into [:a] (concat [:b] [:c]))        ; => [:a :b :c]
(Math/cos 0)                          ; => 1.0
```

## Steps

1. If `depth` is 0, return `[]`.
2. `x2` and `y2` are the end of the line.
3. `(into [line] (concat (branch x2 y2 (* len 0.7) (- angle 0.5) (dec depth)) (branch x2 y2 (* len 0.7) (+ angle 0.5) (dec depth))))`.
