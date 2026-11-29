**Tools:** `try` / `catch Throwable` in Clojure, and `ex-message`. Keep the
`<!` **outside** the `try`, and wrap only the call to `f`.

```clojure
(try
  {:ok (risky 1)}
  (catch Throwable t
    {:error (ex-message t)}))
```

## Steps

1. Start a `go` block and take the value from `ch` with `<!`.
2. Call `f` on it inside `try`, building `{:ok ...}`.
3. In `catch Throwable`, build `{:error (ex-message t)}`.
4. The `try` is the last expression of the `go`, so its value is delivered.
