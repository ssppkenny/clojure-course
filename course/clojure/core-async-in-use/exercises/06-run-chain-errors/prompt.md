Extend `run-chain` from the last exercise. Now an `:enter` function can **throw**, and interceptors can have a third function, `:error`, that takes the context and returns a context.

The rules:
1. Going down, if an `:enter` throws, **stop going down**. Put the exception's message in the context as `:error` (`(assoc ctx :error (ex-message t))`). The interceptor that threw still counts as **entered**. Interceptors after it are never entered.
2. Going back up, over the entered interceptors in reverse order: **while the context has an `:error`**, call each interceptor's `:error` function (skip it if it has none); **when there is no `:error`**, call its `:leave` function as before.
3. An `:error` function **handles** the error by removing it: `(dissoc ctx :error)`. After that the outer interceptors run their `:leave` again, just like code after a `try/catch`.

A helper `step` (with `:enter`, `:leave` and `:error` that each add a mark to `:trace`) and a throwing interceptor `boom` are already defined.

```clojure example
(run-chain [{:enter #(update % :n inc)}
            {:enter (fn [_] (throw (ex-info "bad" {})))}]
           {:n 0})
; => {:n 1, :error "bad"}
```
