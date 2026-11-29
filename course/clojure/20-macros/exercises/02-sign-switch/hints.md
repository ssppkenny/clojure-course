**Tools:** a backquote makes a template, and `~x` inserts the value of `x` into it. A syntax-quoted template turns plain
symbols such as `cond` and `neg?` into fully qualified ones (`clojure.core/cond`), which avoids name confusion.

```clojure
(defmacro twice [form]
  `(do ~form ~form))
(macroexpand-1 '(twice (inc 1)))     ; => (do (inc 1) (inc 1))
```

## Steps

1. Define `sign-switch` with the same four parameters.
2. The body is a backquote followed by the `cond` expression you want to produce.
3. Put a `~` in front of each of `n`, `neg`, `zero` and `pos`.
