**Tools:** `(r/map f coll)` describes a mapping without building a new sequence. `(r/fold f coll)` reduces a vector in
parallel chunks, using `f` both to reduce each chunk and to combine the chunks.

```clojure
(r/fold + (r/map inc [1 2 3]))    ; => 9
```

## Steps

1. Square each number: `(r/map #(* % %) numbers)`.
2. Sum with `(r/fold + ...)`.
