**Tools:** `(macroexpand-1 form)` expands one macro call and returns the resulting code, as data. The form
must be **quoted**, or the call would just run.

```clojure
(defmacro twice [form] `(do ~form ~form))
(macroexpand-1 '(twice (inc 1)))     ; => (do (inc 1) (inc 1))
```

## Steps

1. `expanded` is a `def`.
2. Its value is `(macroexpand-1 ...)` of the quoted call.
3. The call to quote is `'(unless (> 1 2) :ok)`.
