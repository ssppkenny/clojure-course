Asynchronous code that takes a **callback** is hard to test: the answer arrives later, somewhere else. Write the small tool that fixes this.

`(await-callback f ms)` calls `(f callback)`, where `callback` is a function of one argument that `f` (or something `f` starts) will call with the answer. Then it **waits up to `ms` milliseconds** and returns the answer. If the callback has not been called by then, return `:timed-out`.

Use a `promise`, so that the waiting needs no channel and no loop.

```clojure example
(await-callback (fn [cb] (cb 42)) 500)
; => 42

(await-callback (fn [cb] nil) 50)
; => :timed-out
```
