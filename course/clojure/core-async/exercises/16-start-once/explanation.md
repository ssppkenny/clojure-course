A normal channel gives each value to **one** taker. A **promise channel**, `(a/promise-chan)`, holds **one** value and gives that same value to **every** taker, now and for ever. Later puts are ignored.

```clojure
(let [p (a/promise-chan)]
  [(a/>!! p :first) (a/>!! p :second)      ; => [true true]: the second is accepted, but ignored
   (a/<!! p) (a/<!! p) (a/<!! p)])         ; => :first three times, and it is not consumed
```

That makes it the core.async version of the `promise` from [Threads, Promises, and Futures](/lesson/clojure/17-threads-promises-and-futures), a one-time result: "the config has loaded", "the connection is ready". Many processes can wait on it, and the ones that come late get the answer immediately. Closing a promise channel without a value makes takers get `nil`.

It also composes with everything else you know about channels: you can put it in an `alts!` with a timeout, for example, which a plain promise can't do.

In this task you write `start-once`: given a function, run it on a thread **once**, and return a promise channel that delivers its result. Any number of takers must get the same result, and the function must not run again.
