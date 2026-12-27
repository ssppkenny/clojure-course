**Tools:** `if-let`, `get`, `try` with `catch Exception e`, `ex-message`, `str`.

```clojure
(try {:ok (/ 1 0)} (catch Exception e {:error (ex-message e)}))      ; => {:error "Divide by zero"}
(if-let [f (get {:a inc} :a)] (f 1) :none)                           ; => 2
```

## Steps

1. `(if-let [f (get commands cmd)] ... {:error (str "unknown command: " cmd)})`.
2. In the first branch: `(try {:ok (f args)} (catch Exception e {:error (ex-message e)}))`.
