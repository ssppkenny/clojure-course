**Tools:** `assoc` returns a changed copy. `(quot minutes 5)` counts the full 5-minute periods. `(max 0 x)` keeps a number
from going below zero.

```clojure
(quot 23 5)      ; => 4
```

## Steps

1. In a `let`, work out `minutes` as `(- end (:start rental))`.
2. The new rental is `(assoc rental :end end :minutes minutes)`.
3. The new bike is `(assoc bike :status :docked :battery (max 0 (- (:battery bike) (quot minutes 5))))`.
4. Return `{:rental ... :bike ...}`.
