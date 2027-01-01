**Tools:** `into` with a transducer, a map with two functions, `fn`.

```clojure
(into [] (filter even?) [4])     ; => [4]    the message goes through, a vector of what comes out
(into [] (filter even?) [3])     ; => []
```

## Steps

1. Return a map with `:init` and `:step`.
2. `:init` is `(fn [] nil)`.
3. `:step` is `(fn [state msg] ...)` and returns a vector of two things: `state`, and `(into [] xf [msg])`.
