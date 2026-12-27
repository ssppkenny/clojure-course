**Tools:** `reduce` (twice, one inside the other), `fn`.

```clojure
(reduce + 0 [1 2 3])                                 ; => 6
(reduce (fn [acc xs] (+ acc (reduce + 0 xs))) 0 [[1 2] [3]])     ; => 6
```

## Steps

1. The outer `reduce` goes over the frames; the state is the accumulator.
2. For one frame: `(step (reduce handle-input state inputs))`.
