**Tools:** `(Thread. f)` makes a thread that will run the function `f` (a Clojure function is a
`Runnable`). `(.start thread)` starts it, and returns immediately. `(.join thread)` waits for a
thread to finish.

```clojure
(let [t (Thread. #(println "hi from another thread"))]
  (.start t)
  (.join t))
```

## Steps

1. Define `run-in-thread` with one parameter, `f`.
2. In a `let`, make the thread: `t (Thread. f)`.
3. Start it with `(.start t)`, then make `t` the last expression, so it is returned.
