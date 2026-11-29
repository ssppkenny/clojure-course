Many APIs allow only so many requests per second. A **throttle** is a pipeline stage that passes values on, but never faster than a fixed rate. In core.async it is a tiny process: pass a value on, then wait.

It uses pieces from the whole course:

- a stage that takes from `in` and returns `out` at once ([Pipeline stages](#04-filter-stage));
- `go-loop`, `<!`, `>!`, and closing `out` when `in` ends ([Waiting in go blocks](#02-doubler) and [Closing](#03-sum-all));
- `(timeout ms)` as a pause: `(<! (timeout ms))` parks for that long ([Timeouts](#05-take-or-late)).

The skeleton:

```clojure
(go-loop []
  (if-some [v (<! in)]
    (do (>! out v)
        (<! (timeout 100))      ; the pause
        (recur))
    (close! out)))
```

Because the stage takes the next value only **after** it has waited, the producer is slowed down too. This is backpressure again ([Buffers and backpressure](#09-buffers)): nothing piles up. With three values and a 100 ms pause the whole run takes about 300 ms, which is how the checks tell a real throttle from a stage that simply passes everything on.

In this task you write `throttle`: given an input channel and a number of milliseconds, it returns an output channel. Every value is passed on, in order, and after each one the stage waits that many milliseconds before taking the next. When the input closes, the output closes.
