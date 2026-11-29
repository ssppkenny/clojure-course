`go` blocks are cheap because they share a small, fixed pool of threads (eight by default). When a go block waits with `<!` or `>!` it *parks*: it gives its thread back so another go block can run. That only works for waiting on **channels**.

Some work really **blocks** a thread: `Thread/sleep`, a database call, an HTTP request, reading a file. Do that inside a `go` block and you hold up one of the few shared threads. A handful of such blocks and *every* go block in the program stalls.

**Use a real thread for blocking work:**

- `(a/thread body)` runs `body` on its own new thread and returns a channel with the result, just like `go`.
- `a/<!!` and `a/>!!` are the **blocking** versions of `<!` and `>!`: they hold up the calling thread until they can finish. They work anywhere **outside** `go` blocks, and they are fine inside `thread`.

```clojure
(a/<!! (a/thread (Thread/sleep 100) :done))      ; => :done
```

The rule of thumb: **`go` to wait on channels, `thread` to call blocking code.** (`thread` is the channel-returning cousin of the plain `Thread`, `future` and `deref` from [Threads, Promises, and Futures](/lesson/clojure/17-threads-promises-and-futures): where a future gives you a value to `deref`, `thread` gives you a channel to take from.)

**Doing blocking jobs at the same time.** Start several threads first and collect their results afterwards: that is how blocking work overlaps. One trap: `map` is lazy, so `(map #(a/thread ...) items)` starts nothing until something reads the sequence. Use `mapv` (or `doall`) to start them all **now**, and only then collect.

In this task `slow-square` blocks for 200 ms (think of a database call). You start one thread per item, so that all the waiting overlaps, and collect the answers in the original order.
