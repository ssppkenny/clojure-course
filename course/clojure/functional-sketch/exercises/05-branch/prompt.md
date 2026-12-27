Write `branch`. It draws a tree with a function that calls itself. It takes five numbers: `x` and `y` (where the branch starts), `len` (its length), `angle` (its direction, in radians) and `depth` (how many levels of branches are left). It returns a **vector of line commands**. A line command is a map `{:op :line :x1 .. :y1 .. :x2 .. :y2 ..}`.

- When `depth` is `0`, the result is the empty vector `[]`.
- Otherwise the result starts with **one line**, from `(x, y)` to `(x + len × cos(angle), y + len × sin(angle))` (use `Math/cos` and `Math/sin`). After it come **all the lines of two smaller branches**, first one and then the other. Both start at the end of that line, have the length `len × 0.7` and a depth one smaller.
  The first has the angle `angle − 0.5`, the second the angle `angle + 0.5`.

So depth 1 gives 1 line, depth 2 gives 3 lines, depth 3 gives 7 lines.

```clojure example
(branch 0.0 0.0 10.0 0.0 0)
; => []

(branch 0.0 0.0 10.0 0.0 1)
; => [{:op :line, :x1 0.0, :y1 0.0, :x2 10.0, :y2 0.0}]

(branch 0.0 0.0 10.0 0.0 2)
; => [{:op :line, :x1 0.0, :y1 0.0, :x2 10.0, :y2 0.0}
;     {:op :line,
;      :x1 10.0,
;      :y1 0.0,
;      :x2 16.14307793323261,
;      :y2 -3.355978770229421}
;     {:op :line,
;      :x1 10.0,
;      :y1 0.0,
;      :x2 16.14307793323261,
;      :y2 3.355978770229421}]

(count (branch 50.0 100.0 20.0 (- (/ Math/PI 2)) 5))
; => 31
```
