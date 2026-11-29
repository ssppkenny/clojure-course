**Tools:** `(a/promise-chan)`, `a/thread` for the blocking work, and `a/>!!`
or `a/put!` to deliver the value.

```clojure
;; a similar function: a channel that says :done after a delay
(defn done-later [ms]
  (let [p (a/promise-chan)]
    (a/thread (Thread/sleep ms)
              (a/>!! p :done))
    p))
```

## Steps

1. Make the promise channel `p`.
2. Start a `thread` that calls `(f)`, and puts the result on `p`.
3. Return `p` straight away, without waiting for the thread.
