**Tools:** `(peek v)` is the last item of a vector, or `nil` if it is empty. `(pop v)` is the vector without its last item,
and it throws on an empty vector. `empty?` tells you whether there is anything to pop.

```clojure
(peek [1 2 3])     ; => 3
(pop [1 2 3])      ; => [1 2]
```

## Steps

1. `last-action` is `(peek history)`.
2. `undo` checks `(empty? history)` first: if so, return `history` itself.
3. Otherwise return `(pop history)`.
