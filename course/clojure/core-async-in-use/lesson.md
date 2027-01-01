---
id: clojure/core-async-in-use
title: core.async in Use: Patterns and a Pure Core
source: original
requires: [clojure/core-async, clojure/transducers]
---
The first lesson on core.async taught **how**: channels, `go` blocks, buffers, timeouts. This one is about
**when**, and about the **shape** of a program that uses channels. The question it asks is not "how do I write this
with channels?" but **"how little of my program needs to know about channels?"** The answer is: as little as
possible. Keep the logic **pure** (plain functions and data), and use channels only at the **edge**, where values
really arrive over time. That is the idea of [The Shape of Every App](/lesson/clojure/pure-core-thin-shell) applied
to asynchronous code.

The ideas in this chapter follow a conference talk, [Core.Async in Use, by Timothy Baldridge](https://www.youtube.com/watch?v=096pIlA3GDo).
The text, the code and the exercises here are original.

Try every line in the Scratchpad. Start with this line:

```clojure
(require '[clojure.core.async :as a
           :refer [chan go go-loop <! >! close!]])
```

**The tasks**

*Say what, not how:* [1. Rebatching without a loop](#01-rebatcher).

*One callback:* [2. A callback as a plain value](#02-await-callback),
[3. One callback, stop early, errors as a value](#03-collect-all).

*Declare the need:* [4. Components that only declare what they need](#04-render-all).

*The stack as data:* [5. The call stack as data](#05-run-chain),
[6. Errors travel back up](#06-run-chain-errors), [7. Waiting in one place](#07-run-chain-async).

*A graph of pure nodes:* [8. A transducer as a node](#08-xf-node), [9. Running a graph](#09-run-graph),
[10. A graph that answers questions](#10-feeders).

*At the edge:* [11. Errors inside a channel's transducer](#11-safe-chan).

## Every library is a trade

A library gives you something, and asks for something in return. The price can be small (one more dependency to
keep up to date) or large (a **new way of thinking** for the whole program). core.async is on the large side: once
channels are in your code, the code behaves differently. A function that reads a channel does not return the same
thing twice. Whether it works depends on what other processes are doing. So it is worth asking, before each use,
**is what I get worth the price?** Sometimes yes. This chapter shows what it looks like when the answer was no,
and what to do instead.

## Smell 1: a hand-written loop

You have channels of *chunks* (vectors of items) of uneven size, and you want a channel of chunks of a fixed size.
Everyone who learns core.async writes something like this:

```clojure
(defn rebatch [in max-size]
  (let [out (chan)]
    (go-loop [acc []]
      (if-some [chunk (<! in)]
        (let [acc (concat acc chunk)]
          (if (>= (count acc) max-size)
            (do (>! out acc) (recur []))
            (recur acc)))
        (close! out)))
    out))
```

It looks fine, and it mostly works. Here is what is wrong with it:

1. **Waiting is in the middle of the logic.** `<!` and `>!` return different things depending on what every other
   process is doing. The rule "cut into batches" is mixed with the mechanics of moving values, so you can only test
   it by running channels.
2. **Low-level details leak in.** `concat` does not copy. It makes a new lazy sequence on top of the old one. If
   the batches are big and the chunks small, the layers pile up, every read goes down through all of them, and
   `count` walks the whole thing every time. Here is how deep the layers can go:

   ```clojure
   (count (reduce concat [] (repeat 1000 [1 2])))    ; => 2000
   (try (count (reduce concat [] (repeat 100000 [1 2])))
        (catch StackOverflowError e :overflow))
   ; => :overflow
   ```

   You chose `vector`s and `concat` because you wanted to think about batching, and now you must think about how
   lazy sequences work.
3. **The function makes its own channel.** The caller cannot choose a buffer size, or anything else about `out`.
4. **There is no error handling.** If one chunk is a number and not a vector, `concat` throws inside the `go` block.
   The block dies quietly, `out` is never closed, and the reader waits for ever.
5. **It is easy to get wrong.** You must remember to close `out`, and to return `out` and not some other channel.
   If you forget, it still compiles and runs, and just never delivers.

## The fix: say what, not how

The same job, as a **transducer**:

```clojure
(defn rebatcher [n] (comp cat (partition-all n)))
(into [] (rebatcher 3) [[1 2] [3] [4 5 6 7]])
; => [[1 2 3] [4 5 6] [7]]
```

`cat` joins the chunks into one stream of items. `(partition-all n)` cuts the stream into groups of `n` (the last
may be shorter; this is a little different from the loop above, which cut when it had *at least* `max-size`). It is a
**pure function of data**: no channels, so you test it with a vector, as in the line above. There is no loop to
get wrong, and if the Clojure team ever makes `partition-all` faster, you get the gain for free. This is the reason
to use a high-level language.

Now put it on a channel, **where the caller chooses the buffer**:

```clojure
(let [c (chan 5 (rebatcher 3))]
  (a/onto-chan!! c [[1 2] [3] [4 5 6 7]])
  (a/<!! (a/into [] c)))
; => [[1 2 3] [4 5 6] [7]]
```

`(chan 5 xf)` is a channel of buffer size 5 that applies `xf` to every value put on it. You can also connect two
existing channels with `(a/pipe in (chan 100 (rebatcher 3)))`, or run work on several threads with `a/pipeline`.
If you do not yet know transducers well, stop here and read the lesson on them. It is the best single step you
can take to write better core.async code.

## Smell 2: callbacks turned into channels, and everything follows

Many APIs are asynchronous with a **callback**: you call a function and give it a function to call when the data is
there. It seems natural to wrap that in a channel:

```clojure
(defn get-value [k callback]        ; pretend: a call over the network
  (future (Thread/sleep 10) (callback (* 10 k))))
(defn value-chan [k]
  (let [ch (chan 1)] (get-value k #(a/put! ch %)) ch))
(defn sum-values [ks]
  (go-loop [ks ks, total 0]
    (if (seq ks)
      (recur (rest ks) (+ total (<! (value-chan (first ks)))))
      total)))
(a/<!! (sum-values [1 2 3]))                ; => 60
```

It works, but look what happened to `sum-values`. It was supposed to return a **number**. Now it returns a
**channel that will hold a number**. Asynchrony is **contagious**: every function that calls it must become
asynchronous too, or block, and so on up to the top of the program. If `get-value` can fail, then **every** value
that comes out of a channel might be an error, and every `<!` needs a check. That is a heavy price for summing three
numbers. The rest of this chapter is about paying it **once**, at the edge, and not in every function.

## Three questions before a channel

Before you write a `go` block, ask in this order:

1. **Do I need asynchrony at all?** (Pattern 0.)
2. **Can the logic be a pure function or a transducer, with the waiting done outside it?** (Patterns 1 and 4.)
3. **Can the framework or a runner hide the waiting from the code I write?** (Patterns 2 and 3.)

Only when the answers are no, use channels, and put them at the edge.

## Pattern 0: do not be asynchronous

Asynchronous code is **non-deterministic** (it depends on timing) and it **adds ways to fail**. So if you can do
without it, do. A nightly job on a server that nobody watches does not need to open ten thousand database
connections to finish as fast as possible. If it finishes in an acceptable time with **one or two threads and a
plain loop**, write it that way. It is easier to read, to test and to debug.

| You probably **do not** need asynchrony | You probably **do** |
|---|---|
| a batch job that finishes in time as it is | thousands of operations waiting on the network at once |
| one request at a time | reacting to **several** event sources at once (`alts!`) |
| you need `pmap` or a few threads for speed | a UI or a server that must stay responsive while waiting |
| the steps are short and pure | timeouts, cancelling, limits on how fast work flows (backpressure) |

## Pattern 1: one callback, a transducer and a reducing function

Suppose the data comes in **pages**, and each page arrives by callback: `(fetch-page index callback)`. Instead of
turning that into a channel, write one function that takes **everything the caller wants to say** about the result:

- a **transducer** `xf`: what to do with the items,
- a **reducing function** `rf` and a start value `init`: what to collect them into,
- **one callback** `done`: who to tell when it is finished.

```clojure
(defn collect-all [fetch-page xf rf init done]
  (let [rf' (xf rf)]
    (letfn [(next-page [index acc]
              (fetch-page index
                          (fn [page]
                            (if (empty? page)
                              (done (rf' acc))
                              (next-page (inc index)
                                         (reduce rf' acc page))))))]
      (next-page 0 init))))
```

A pretend service with four pages of five numbers each, and a use of the function:

```clojure
(defn fake-pages [index callback]
  (callback (if (< index 4)
              (vec (range (* 5 index) (* 5 (inc index))))
              [])))
(collect-all fake-pages (comp (filter even?) (map inc)) conj [] identity)
; => [1 3 5 7 9 11 13 15 17 19]
```

Look at what the caller did **not** have to do: no channel, no `go` block, no loop. The call says *what the items
are* (the even ones, plus one), *what to make of them* (a vector) and *who wants the answer*. Why this is good:

- **It works with everything.** The callback can complete a promise, put on a channel, or update a UI. You do
  not force a concurrency library on whoever uses your code. That is the right interface for a **library**.
- **The logic is the transducer.** You can test it alone, and reuse it on a vector, a channel or a file.
- **Errors can be handled in one place**, the callback. Exercise 3 adds this.
- **It is easy to test.** A callback can be turned into a plain value with a `promise` (exercise 2).
- **No hidden processes**, and so no hidden buffers (next section).

This version has two flaws, which exercise 3 asks you to fix: errors are not handled, and `reduce` does not know about a step such as `take`
that says "enough". It keeps fetching pages that nobody needs.

## A hidden buffer in every process

Here is a fact about channels that surprises people. A `go` block that takes a value from one channel and puts it on
another **holds that value in a local variable while it waits** to put it. That is a buffer of size one that nobody
declared. Count how many values a chain of relay processes accepts before it blocks, when nothing reads at the end:

```clojure
(defn relay [in]                      ; take from in, put on a new channel
  (let [out (chan)]
    (go-loop []
      (when-some [x (<! in)] (>! out x) (recur)))
    out))
(defn accepted [n-relays]             ; how many puts are taken at once?
  (let [head (chan)]
    (reduce (fn [in _] (relay in)) head (range n-relays))
    (Thread/sleep 100)
    (count (filter true?
                   (doall (for [i (range 10)]
                            (let [ok (a/offer! head i)]
                              (Thread/sleep 20)
                              ok)))))))
(accepted 0)                        ; => 0
(accepted 1)                        ; => 1
(accepted 3)                        ; => 3
```

Each relay holds one value: three relays, three values held. A program made of many small relay processes has a
lot of buffering that nobody sized, which makes the flow of work hard to predict. Prefer **few processes**. Put a
transducer **on a channel** instead of writing a relay `go` block for every small transformation.

## Pattern 2: the framework hides the waiting

A user interface has to show data that lives on a server. The code that writes the screen does not need to know
about requests, delays or errors. It can **declare** what it needs, and leave the fetching to the framework. A
component is then **two pure functions**:

```clojure
(def user-card
  {:query  (fn [{:keys [id]}] [[:user id]])       ; what data do I need?
   :render (fn [{:keys [id]} data]                ; draw it when here
             [:p (get data [:user id])])})
(defn show [component params fetch]
  (let [data (fetch ((:query component) params))]   ; only this waits
    ((:render component) params data)))
(show user-card {:id 7} (fn [queries] {[:user 7] "Ann"}))
; => [:p "Ann"]
```

The component **never sees the waiting**. The framework calls `:render` only when the data is there. If the
parameters change, it asks `:query` again. The consequences are all good:

- the component code is **fully synchronous and pure**: you test it by calling it with a map,
- the needs are **explicit data**, so the framework can collect the needs of a hundred components and make **one**
  request for all of them (exercise 4),
- the needs can be checked with `clojure.spec`, or tested with generated data.

The lesson to take out of the UI world: **can you wrap the non-determinism so that the people writing the business
logic never touch it?**

## Pattern 3: turn the call stack into data

An HTTP request passes through many steps: parse the parameters, check who is calling, do the work, encode the
answer. The classic way is functions that call functions, so the order lives in the **call stack**, which you cannot
see or change. The pattern here is to make that stack a **vector of maps** (called **interceptors**), each with up to
three functions of a **context** map:

```clojure
(def chain
  [{:name :params  :enter (fn [ctx] (assoc ctx :params {:id 7}))}
   {:name :json    :leave (fn [ctx] (update ctx :response pr-str))}
   {:name :handler
    :enter (fn [ctx]
             (assoc ctx :response {:user (get-in ctx [:params :id])}))}])
```

A runner goes **down** the vector calling every `:enter`, and then **back up** calling every `:leave`. An interceptor
that fails has an `:error` function that the runner calls on the way back, for the ones already entered. Exercises
5 and 6 write this runner.

Why is this a good fit for asynchronous code? Because **the steps stay synchronous**. The only rule that the runner
needs is: *if a function returns a **channel**, wait for the context to come out of it, and continue with that.*
Most steps never think about asynchrony, and the few that talk to a database return a channel. The waiting lives
in **one place**, the runner (exercise 7). And because the chain is **data**:

- a step can **add more steps** to the chain while it runs (this is how a router picks the handler),
- the same chain can be **run again** from a point, for example to send many messages on one connection,
- the same idea runs a message queue: if the whole chain succeeds, acknowledge the message; if not, reject it.

## Pattern 4: a graph of pure nodes

The last pattern is the most general. Draw your program as a **graph**: **nodes** that compute, and **connections**
that carry messages between them. Make each node a **pure function of its state and a message**. It returns its
new state and the messages to send on:

```clojure
(def distinct-node
  {:init (fn [] #{})
   :step (fn [seen msg]
           (if (seen msg) [seen []] [(conj seen msg) [msg]]))})
(let [[s1 out1] ((:step distinct-node) #{} :a)
      [s2 out2] ((:step distinct-node) s1 :a)]
  [out1 out2])                                     ; => [[:a] []]
```

The connections are **plain data** too, a map from a node to the nodes it feeds: `{:in [:dedupe], :dedupe [:out]}`.
What you gain:

- **each node is easy to test**: give it a state and a message, and check what comes out,
- **the connections are explicit**, so the program can answer questions about itself ("which nodes feed this
  one?", exercise 10), and draw itself as a diagram,
- **you already have most of the nodes**: `filter` and `map` are transducers, and a transducer is easy to turn
  into a node (exercise 8). A step that must remember things, like `distinct`, keeps its memory in the node's state,
  as `distinct-node` does,
- **the whole graph runs as a pure function** of the nodes, the connections and the input messages (exercise 9),
- to run it **in parallel**, put each node on a `go` block later. That is a choice you make at the end, not a
  design you had to start with.

You may think of **actors**. They look similar, and the differences are worth knowing. In most actor libraries the
connections are **implicit** (any actor may send to any other), sending messages happens inside the user code, the
state is hidden, and every actor has **one** mailbox. A data-flow graph of pure nodes makes the connections
explicit, keeps the nodes pure, and lets a node have **several inputs**.

## The pattern of patterns

| Idea | In practice |
|---|---|
| **Keep the user space pure.** | Waiting, channels and timing stay out of the code you read and change every day. |
| **Get the asynchronous part right once.** | Write it in one place, test it hard, and leave it alone. |
| **Make the connections explicit.** | Data about what talks to what can be tested, drawn and checked. |
| **Use core.async to enable a better design, not as the design.** | It is a tool you may use, and often need not. |

Here is a picture to remember. Imagine a colleague proposes this: *every function gets an atom inside, we do not use
local variables any more, we put all the data in the atom and pass the atom to the next function.* You would say:
that is mutation in every function, why do it? Yet some code uses channels in exactly that way: every function
reads from a channel, writes to a channel, and its result depends on what happens elsewhere. We chose a functional
language to have **immutable values, determinism and strong abstractions**. Do not lose them because a new
library is exciting.

## When core.async is the right tool

core.async is very good at some jobs, as long as you use it **at the edge**:

| The job | Reach for |
|---|---|
| many waiting operations at once, with limits (backpressure) | channels with buffers, `pipeline-async` |
| reacting to several event sources, or a timeout | `alts!` with `timeout` |
| fan-out to several readers, or routing by type | `mult`, `pub` and `sub` |
| a producer and a consumer that run at different speeds | a buffered channel |
| code that is CPU-bound and can simply run in parallel | `pmap` or a thread pool; channels add nothing |
| callbacks, when you want to hand the result to any library | one callback, a transducer and a reducing function |
| a result that the caller will block on | a `promise` or `future` |

## Summary

- A library is a trade. Ask **when** to use core.async, and not only how.
- Hand-written `go-loop`s mix logic with waiting, leak details, and fail silently. Say **what** you want with a
  transducer, and put it on a channel: `(chan 100 xf)`.
- Asynchrony is contagious. Pay for it **once, at the edge**.
- Patterns: **do not be async** when you need not; **one callback with a transducer and a reducing function**;
  **declare the needs and let a framework wait**; **the stack as data (interceptors)**; **a graph of pure nodes**.
- Every process in a chain holds one value: prefer few processes and transducers on the channels.
- Errors in a channel's transducer are **printed and lost** unless you give the channel an exception handler that
  turns them into values (exercise 11).
- Keep your user space pure, make connections explicit, and use core.async to **enable** a cleaner design.
