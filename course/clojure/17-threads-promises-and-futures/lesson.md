---
id: clojure/threads-promises-and-futures
title: Threads, Promises, and Futures
source: original
requires: [clojure/interoperating-with-java]
---
A modern computer can do many things at once, and a program that waits for the network while other work sits idle
wastes it. A **thread** is a separate line of execution inside your program: with several threads, several things can
happen at the same time. This lesson shows how to start threads, why sharing data between them is dangerous, how
Clojure's immutable values make most of that danger disappear, and the simple tools, **promises** and **futures**,
for getting an answer back from another thread.

> **Looking ahead:** the core.async lesson later in the course builds a higher-level model on top of these ideas:
> its task [Threads and blocking](/lesson/clojure/core-async#08-squares-in-threads) shows `thread` and `<!!` (the
> channel-returning cousins of `Thread` and `deref`), and
> [One answer for everyone](/lesson/clojure/core-async#16-start-once) shows the channel version of a promise.

## Starting a thread

Every program has one thread to begin with. To start another, use Java's `Thread` class (from the previous lesson),
giving it a function to run:

```clojure
(defn count-slowly []
  (dotimes [i 3]
    (Thread/sleep 500)
    (println "tick" i)))

(def worker (Thread. count-slowly))
(.start worker)            ; returns immediately; the ticks arrive in the background
```

`.start` does not wait. The new thread runs on its own while your code carries on. To wait for a thread to finish,
call `.join`:

```clojure
(.join worker)             ; pauses here until the worker is done
```

(`join` tells you the thread has finished, but not what it produced; it returns `nil`.)

## The danger: shared, changing data

Two threads that change the same thing, without coordination, produce results that depend on how fast each happens to
run. That is a **race condition**. Imagine two threads each doing `(def winner "me")` with a different name: which
name is there afterwards? It depends on timing and may differ from run to run, and the bug will appear only
sometimes, which makes it very hard to find.

The more shared mutable state your program has, the more of these hazards it contains.

## Immutability to the rescue

Here is where Clojure's design pays off. If the data is **immutable**, threads cannot interfere with it. A thread can
take a vector or a map and read it as much as it wants, knowing that no other thread can change it under its feet:

```clojure
(def orders [{:id 1 :total 30} {:id 2 :total 45}])

(.start (Thread. #(println "sum:" (apply + (map :total orders)))))
(.start (Thread. #(println "count:" (count orders))))
```

Neither thread can affect the other or the original data. As long as your threads work with ordinary Clojure values
and do not rewrite shared vars, there is nothing to collide over.

**Dynamic bindings** are safe in the same way. A `binding` applies only to the thread that made it, so two threads can
set the same dynamic var to different values at once without noticing each other.

## Getting a result back: promises

Most of the time you want an *answer* from the other thread. A **promise** is a box that starts empty and can be
filled exactly once. One thread fills it with `deliver`, and another reads it with `deref` or `@`, and **waits** until
there is something to read:

```clojure
(def answer (promise))

(.start (Thread. #(deliver answer (apply + (range 1 101)))))

@answer        ; => 5050, after waiting for the other thread if necessary
```

A promise is a clean one-way hand-over of a single value between threads, and there is no way to corrupt it,
because it can be delivered only once.

## Futures: a promise with its own thread

Starting a thread, creating a promise, delivering into it: this is so common that Clojure packages it as `future`.
You give it some expressions; it runs them on another thread and hands you something to `deref`:

```clojure
(def total (future (apply + (map :total orders))))

@total         ; => 75, waiting if the work is not finished yet
```

Use a future when you simply want some work done in the background. It also looks after creating and reusing threads
for you, which matters, because threads are expensive: each uses real memory and takes time to start.

## Do not wait for ever

`deref` and `join` **block**: they stop the calling thread until the answer comes. If the answer never does (the
other thread failed, or a promise was never delivered), your program waits for ever. In real code give `deref` a
timeout and a fallback value:

```clojure
(deref answer 500 :timed-out)      ; wait at most half a second, then return :timed-out
```

## Many jobs at once

Futures make a parallel `map` easy: start one future per item, then collect the results. The only subtlety is that
`map` is lazy, so you must force the futures to be created *before* you start waiting for any of them:

```clojure
(defn my-pmap [f coll]
  (let [pending (doall (map (fn [x] (future (f x))) coll))]   ; doall starts every future now
    (map deref pending)))
```

Without the `doall`, each future would be created only as its result was needed, and the work would run one item at a
time. Clojure's own `pmap` is a cleverer version of this. There is overhead in every future, so `pmap` only pays
off when each item takes real time to compute.

## A few more facts

- The Java thread pool classes (`java.util.concurrent.Executors`) give you control when you need a fixed number of
  threads. Clojure's futures use a pool behind the scenes.
- The JVM does not exit while ordinary threads are still running. A thread marked as a **daemon**
  (`(.setDaemon t true)`) is stopped without warning when the main thread finishes.
- `Thread/sleep` pauses for *at least* the time you ask. Do not depend on exact timing.

## Parallel shortcuts

`pvalues` evaluates several expressions in parallel, and `pcalls` does the same for several functions of no arguments. Both
return the results in order:

```clojure
(pvalues (+ 1 2) (* 3 4))         ; => (3 12)
(pcalls (fn [] :a) (fn [] :b))    ; => (:a :b)
```

For a large computation over a vector, the reducers library splits the work into chunks, reduces the chunks in parallel and
combines the results:

```clojure
(require '[clojure.core.reducers :as r])
(r/fold + (r/map inc (vec (range 1000))))   ; => 500500
```

`fold` only runs in parallel on vectors and maps, and the function must be safe to apply in any grouping, as `+` is. Like
`pmap`, all of these only pay off when each piece of work is big enough to be worth a thread.

## Queues and workers

Many programs are a stream of jobs and a pool of workers that take them. A persistent queue in an atom looks like the
answer but isn't: `swap!` gives back the new queue, not the item you popped, so two workers can't safely take turns. And it
has no way to make a worker **wait** for the next job. Java's concurrent queues do both. `.take` on a
`LinkedBlockingQueue` blocks until there is an item, and `.poll` with a timeout gives up after a while:

```clojure
(def jobs (java.util.concurrent.LinkedBlockingQueue.))
(.put jobs :wash)
(.put jobs :dry)
(.take jobs)                                                        ; => :wash
(.poll jobs 100 java.util.concurrent.TimeUnit/MILLISECONDS)         ; => :dry
(.poll jobs 100 java.util.concurrent.TimeUnit/MILLISECONDS)         ; => nil
```

An **executor** is a ready-made pool of threads. You hand it functions with `.submit`, because every Clojure function is a
`Callable`, and get back a Java future to `deref` or `.get`:

```clojure
(def pool (java.util.concurrent.Executors/newFixedThreadPool 4))
(def job (.submit pool ^Callable (fn [] (* 6 7))))
(.get job)            ; => 42
(.shutdown pool)
```

The `^Callable` hint picks the right one of `submit`'s overloads. Call `.shutdown` when you are done, or the pool's threads
keep the program alive. Together, a blocking queue and a fixed pool give you a worker pool whose size you control.
core.async's channels and `pipeline` do the same job with less code, and the core.async lesson builds one.

## Summary

Threads let a program do several things at once, and shared changing data makes that dangerous. Immutable values and
per-thread bindings avoid most of the danger. `promise`/`deliver` and `future` bring a result back from another
thread; `deref` waits for it, and should usually have a timeout. In the next lesson you will see what to do when
threads really must share something that changes.
