**Tools:** `try` / `catch Throwable`, `ex-message`, `reduce` over `(reverse entered)`, `contains?`.

```clojure
(try {:ctx (f ctx)} (catch Throwable t {:error (ex-message t)}))
; the try returns a small map, so you can look at it outside the try
(contains? {:error nil} :error)    ; => true     (the message could be nil)
```

## Steps

1. Going down, use `loop` with a list of interceptors still to enter and a vector of those already entered. Add the interceptor to `entered` **before** calling its `:enter`.
2. Call `:enter` inside `try`. If it threw, stop the loop and return the context with `:error`, together with `entered`.
3. Going up: `reduce` over `(reverse entered)`. For each interceptor pick `:error` if `(:error ctx)` is there, and `:leave` if not, and call it if it exists.
