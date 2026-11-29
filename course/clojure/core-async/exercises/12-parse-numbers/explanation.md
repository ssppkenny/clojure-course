In [Parallel jobs](#07-parallel-squares), `pipeline-async` ran asynchronous jobs. When the job is an ordinary function that **blocks**, such as a database lookup, use `pipeline-blocking`:

```clojure
(a/pipeline-blocking n out xf in)
```

It runs up to `n` threads, applies the **transducer** `xf` to each input, writes to `out`, and keeps the input order. When `in` closes, `out` closes too. (`a/pipeline` is the same for pure, CPU-bound work, and runs on the go threads.)

A transducer is a reusable "step" that doesn't care what it is applied to. You already know the pieces: `(map f)` transforms each value, `(filter p)` keeps some, and `(keep f)` transforms and **drops results that are nil**. They are the same functions you use on sequences, called with one argument less.

```clojure
(let [out (chan 8)]
  (a/pipeline-blocking 4 out
                       (map (fn [x] (Thread/sleep 100) (* x x)))
                       (a/to-chan! (range 8)))
  (a/<!! (a/into [] out)))      ; => [0 1 4 9 16 25 36 49]
```

Eight jobs of 100 ms, four at a time: about 200 ms instead of 800, and the results are still in the input order.

In this task `slow-parse` blocks for 200 ms and answers a number, or `nil` for text that isn't a number. You parse all the strings four at a time and drop the ones that don't parse.
