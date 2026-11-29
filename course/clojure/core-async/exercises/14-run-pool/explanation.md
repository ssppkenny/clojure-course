Starting one thread per job is fine for eight jobs and a disaster for eighty thousand, or for jobs that each need one of the five connections a database allows. A **worker pool** runs many jobs with a **fixed number of workers**: `n` workers all take from one shared channel of jobs. Whoever is free takes the next job, so the load balances itself, and **no more than `n` jobs ever run at once**. That limit is what protects a database or an API from being flooded.

```clojure
(let [jobs (a/to-chan! (range 6))
      workers (mapv (fn [id]
                      (a/thread
                        (loop [done 0]
                          (if-some [j (a/<!! jobs)]
                            (recur (inc done))      ; take the next job
                            [id done]))))           ; the channel is closed and empty
                    (range 2))]
  (mapv a/<!! workers))
;; e.g. [[0 4] [1 2]]: how the six jobs were shared varies from run to run
```

The pieces, all familiar:

- a jobs channel from `a/to-chan!`;
- `n` real threads (the jobs block), each looping with `a/<!!` until the jobs channel is closed and empty;
- `(a/merge channels)` to turn the `n` workers' result channels into one;
- `a/into` and `go` to collect everything.

In this task you write `run-pool`: run a function on every item with `n` worker threads, and return a channel that delivers a vector with all the results. The order of the results does not matter.
