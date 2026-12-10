**Tools:** `(.put q x)` adds to the queue. `(.poll q 50 java.util.concurrent.TimeUnit/MILLISECONDS)` takes the next job or
returns `nil` after 50 ms. `(java.util.concurrent.Executors/newFixedThreadPool n)` makes the pool. `.submit` with a
`^Runnable` function starts a worker. `.shutdown` followed by `.awaitTermination` waits for them to finish. Collect the
results in an atom holding a map: `swap!` is safe from several threads.

```clojure
(loop []
  (when-let [job (.poll q 50 java.util.concurrent.TimeUnit/MILLISECONDS)]
    ;; ... do the job ...
    (recur)))
```

## Steps

1. In a `let`, make the queue, the pool and `results` as `(atom {})`. Put every job into the queue with `doseq`.
2. Start the workers: `(dotimes [_ workers] (.submit pool ^Runnable (fn [] (loop [] ...))))`. In the loop, `(swap! results assoc job (f job))`.
3. Then `(.shutdown pool)` and `(.awaitTermination pool 10 java.util.concurrent.TimeUnit/SECONDS)`.
4. Return `@results`.
