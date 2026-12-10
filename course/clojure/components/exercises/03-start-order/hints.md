**Tools:** this is a depth-first walk. To place a component, first place each of its dependencies, then the component
itself, skipping anything already placed. A `reduce` over the names, carrying the vector built so far, with a helper
function that calls itself for the dependencies, does it.

```clojure
(some #{:b} [:a :b])    ; => :b, a quick "is it in the vector?"
```

## Steps

1. Write a helper `(place [order k] ...)` that returns `order` unchanged if `k` is already in it.
2. Otherwise, place all of `k`'s dependencies first: `(reduce place order (deps k))`, then `conj` `k`.
3. `start-order` is `(reduce place [] (keys deps))`, with `place` defined inside it with `letfn` so that it can see `deps`.
