A stage that handles one value at a time is simple, but when every value takes a while (a network call, say), the pipeline crawls. You want **several jobs running at once**, while the results still come out **in the order of the input**.

`(a/pipeline-async n out job in)` does exactly that. It takes values from `in`, starts up to `n` asynchronous jobs at a time, and puts their results on `out` in the original order. When `in` closes, `out` closes too. Your `job` is a function of **two arguments**: the input value and a **result channel**. It must put its result on that channel and then **close** it, which tells `pipeline-async` the job is finished:

```clojure
(let [out (chan 4)]
  (a/pipeline-async 2 out
                    (fn [x result]
                      (go (>! result (* x x))
                          (close! result)))
                    (a/to-chan! [1 2 3]))
  (a/<!! (a/into [] out)))                    ; => [1 4 9]
```

Notice that the job returns quickly: it only *starts* the work, in a `go` block. The result channel carries the answer back whenever it is ready.

In the task the work is done by `square-later`, which waits 300 ms (pretend it is a slow service) before it answers. Running four jobs at a time makes a big difference: you get all your answers in a fraction of the time.
