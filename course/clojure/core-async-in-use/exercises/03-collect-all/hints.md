**Tools:** `comp`, `cat`, `reduced?`, `deref` (`@`), `try` / `catch Throwable`, `ex-message`.

```clojure
(def rf ((comp cat (take 3)) conj))   ; a step chain that works on whole pages
(rf [] [0 1 2 3 4])                   ; => #<Reduced [0 1 2]>
(reduced? (rf [] [0 1 2 3 4]))        ; => true
@(rf [] [0 1 2 3 4])                  ; => [0 1 2]
```

## Steps

1. Build `rf'` as `((comp cat xf) rf)`. Feed it a **whole page** with `(rf' acc page)`.
2. Do that inside `try`, and make the `try` return a small vector such as `[:ok acc']` or `[:error message]`, so that you can look at it outside.
3. `[:error msg]` -> `(done {:error msg})`. `[:ok acc']` with `(reduced? acc')` -> finish with `(rf' @acc')`. Otherwise fetch the next page.
4. An empty page finishes with `(rf' acc)`. A page that is a `Throwable` finishes with `{:error ...}`.
