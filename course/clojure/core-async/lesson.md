---
id: clojure/core-async
title: core.async: communicating processes
source: original
requires: [clojure/state]
---
Most programs have to do several things at once: serve many users, wait for the network while computing
something else, react to events. The last lessons showed one approach, **shared state**: several threads, with
atoms, refs and agents to keep their changes safe. This lesson is about the other great approach,
**communicating processes**: independent processes that share nothing and **talk by sending values through
channels**. It is the model of Go's goroutines and channels, and in Clojure it comes as the `core.async`
library.

**The two ingredients**

- A **channel** is a pipe, a queue that values travel through. One process **puts** a value on it and another
  **takes** it off, in order.
- A **process** is code that puts and takes. A `go` block is a very cheap process: when it has to wait, it
  *parks* and lets other processes use its thread. A `thread` is a real operating-system thread, for code that
  really blocks.

Instead of locking shared data, you build the program out of processes connected by channels.

**How this page works.** There are 18 tasks below. Each begins with an **explanation**, with examples you can
try in the editor, and then asks you to write one function. They build on each other: first channels and `go`
blocks, then pipelines and timeouts, then threads, buffers and fan-out, then error handling and the larger
patterns, ending with a small rate limiter that uses most of what came before.

Every task starts with this already done for you:

```clojure
(require '[clojure.core.async :as a
           :refer [chan close! timeout offer! poll! alts! <! >! go go-loop]])
```

so `chan`, `go`, `<!`, `>!` and the others can be written as they are, and everything else is reached through
the alias `a`, for example `a/thread`, `a/into` or `a/<!!`.

**Reading the results**

- **Run** evaluates your code and shows the value of the last expression. A `go` block returns a *channel*,
  so to see what is in it, take from it: `(a/<!! (go ...))`.
- **Check** tries your function on several cases, each with a time limit. If a process waits for a value that
  never arrives, you will see a *timed out* message instead of a frozen page. That is almost always the bug:
  somebody is waiting for a put that never happens, or for a channel that was never closed.

**The tasks**

*The basics:* [1. Channels](#01-fill), [2. Waiting in go blocks](#02-doubler), [3. Closing](#03-sum-all),
[4. Pipeline stages](#04-filter-stage), [5. Timeouts](#05-take-or-late),
[6. Request and reply](#06-square-server), [7. Parallel jobs](#07-parallel-squares).

*Threads, buffers and fan-out:* [8. Threads and blocking](#08-squares-in-threads),
[9. Buffers and backpressure](#09-buffers), [10. Broadcasting with mult](#10-broadcast),
[11. Routing with pub and sub](#11-split-by-type).

*Pipelines, errors and patterns:* [12. Blocking pipelines](#12-parse-numbers),
[13. Errors in go blocks](#13-try-take), [14. A worker pool](#14-run-pool),
[15. Choosing with priority and default](#15-next-job), [16. One answer for everyone](#16-start-once),
[17. Mixing inputs](#17-mixer), [18. Capstone: a rate limiter](#18-throttle).

## New since the first edition: io-thread

Since core.async 1.8, `io-thread` runs a body of code on a thread meant for blocking work, and returns a channel with the
result, like `go` does:

```clojure
(a/<!! (a/io-thread (Thread/sleep 10) :done))      ; => :done
```

Use it for blocking calls (files, network, `Thread/sleep`) in place of a `go` block. Inside, you use the blocking
operations `<!!` and `>!!`. Virtual-thread support is still being developed in alpha releases of core.async, so this course
does not depend on it.
