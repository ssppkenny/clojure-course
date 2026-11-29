A **stage** is a process with an input channel and an output channel: it takes values from `in`, does something with them, and puts results on `out`. Connect stages (the output of one is the input of the next) and you have a **pipeline**. Each stage is simple, and they all run at the same time.

A well-behaved stage follows three rules, all visible in this example:

```clojure
(defn inc-stage [in]
  (let [out (chan 10)]
    (go-loop []
      (if-some [v (<! in)]
        (do (>! out (inc v))
            (recur))
        (close! out)))     ; the input ended, so the output ends
    out))                  ; return the output channel at once
```

1. **Return the output channel immediately**, so that the caller can connect the next stage. That is why `out` is the last expression, and the `go-loop` is started before it.
2. **Loop until the input is closed.**
3. **Close the output when the input closes**, so that the end of the stream travels down the pipeline.

To try a stage you need an input and a way to collect the output. `(a/to-chan! [1 2 3])` makes a channel that delivers the items and then closes. `(a/into [] ch)` returns a channel that delivers a vector of everything on `ch` once it closes:

```clojure
(a/<!! (a/into [] (inc-stage (a/to-chan! [1 2 3]))))     ; => [2 3 4]
```

A stage doesn't have to put exactly one value for each value it takes. It can put none (that makes it a **filter**) or several. In this task you write a filter: a stage that passes on only the values that satisfy a predicate.
