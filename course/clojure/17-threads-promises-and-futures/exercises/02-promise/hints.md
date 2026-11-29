**Tools:** `(promise)` makes an empty promise, `(deliver p value)` fills it (only once), and
`@p` (or `deref`) gets the value, waiting until there is one.

```clojure
(let [p (promise)]
  (.start (Thread. #(deliver p (+ 1 2))))
  @p)                       ; => 3
```

## Steps

1. Define `compute-in-thread` with one parameter, `f`.
2. Make the promise in a `let`: `p (promise)`.
3. Start a thread whose function calls `(deliver p (f))`.
4. Return `p`, without dereferencing it.
