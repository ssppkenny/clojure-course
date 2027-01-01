When the transducer of a channel throws, the default behaviour is to **print the stack trace and drop the value**. Nothing else happens: the reader never hears about the failure. That is bad in a program that runs for days.

`chan` takes a third argument for this: `(chan buffer xf exception-handler)`. The handler is a function of the exception, and **whatever it returns (if not `nil`) is put on the channel instead of the value**.

Write `(safe-chan n xf)`. It returns a channel with buffer size `n` and the transducer `xf`, where an exception becomes the value `{:error message}` (`ex-message`). Errors are now **ordinary values** in the stream, so the reader can decide what to do with them, and the channel is still alive after them.

```clojure example
(let [c (safe-chan 5 (map #(/ 10 %)))]
  (a/onto-chan!! c [2 0])
  (a/<!! (a/into [] c)))
; => [5 {:error "Divide by zero"}]
```
