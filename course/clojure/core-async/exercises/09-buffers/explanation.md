A channel's **buffer** is what lets a fast producer and a slower consumer work at different speeds, and what happens when the buffer is *full* is an important design decision.

With a **fixed buffer**, such as `(chan 3)`, once three values are waiting, the next put has to **wait**: `>!` parks the producer until the consumer takes something (and `offer!` simply says no). That waiting is **backpressure**: a slow consumer slows a fast producer down, instead of letting values pile up without limit.

Sometimes you would rather lose values than wait. Two other buffers never make a put wait:

- `(a/dropping-buffer n)`: when full, the **new** value is thrown away.
- `(a/sliding-buffer n)`: when full, the **oldest** value is thrown away.

```clojure
(let [c (chan (a/sliding-buffer 3))]
  (doseq [x (range 1 6)] (offer! c x))     ; always accepted
  (close! c)
  (a/<!! (a/into [] c)))                   ; => [3 4 5]: the oldest were dropped
```

With a `dropping-buffer` the same code gives `[1 2 3]`.

Use **sliding** for "I only care about the latest" (a sensor reading, a mouse position) and **dropping** for "if I'm busy, ignore new work".

**Why isn't there an unlimited buffer?** On purpose: an unbounded queue only hides a producer that outruns its consumer, until memory runs out. A channel allows at most 1024 puts to be *waiting*, and beyond that you get an error: `No more than 1024 pending puts are allowed on a single channel. Consider using a windowed buffer.` That is your cue to choose a bounded buffer, or a dropping or sliding one.

You can use the blocking `a/<!!` freely here, since there is no `go` block. In this task you write two functions that differ in one word: one keeps the **last** `n` items, the other the **first** `n`.
