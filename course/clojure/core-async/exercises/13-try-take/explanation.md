What happens when code inside a `go` block (or a `thread`) throws?

```clojure
(a/<!! (go (/ 1 0)))     ; => nil
```

The block stops, its result channel **closes without a value**, and the exception goes only to the thread's uncaught-exception handler (usually a stack trace on stderr, which you won't see on this page). The caller sees plain `nil`, exactly as for any closed channel, and can't tell the difference. Errors vanish **silently**.

The fix is a convention: **never let an exception escape a process.** Catch it inside, and deliver it as a *value*, such as `{:ok result}` or `{:error message}`:

```clojure
(a/<!! (go (try {:ok (/ 1 0)}
                (catch Throwable t {:error (ex-message t)}))))
;; => {:error "Divide by zero"}
```

The consumer can then handle both cases like any other data, much like the `Result` types of other languages.

In this task you write `try-take`: in a `go` block, take one value from a channel, apply a function to it, and deliver `{:ok result}`, or `{:error message}` if the function throws.
