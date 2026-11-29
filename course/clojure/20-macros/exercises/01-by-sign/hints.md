**Tools:** `(defmacro name [params] body)` defines a macro: the arguments arrive **unevaluated**, as code, and the body
returns the code to run instead. Build code with `list` and **quoted** symbols (`'cond`, `'neg?`).

```clojure
(defmacro twice [form]
  (list 'do form form))
(twice (println "hi"))       ; prints hi two times
```

## Steps

1. Start with `(defmacro by-sign [n neg zero pos]`.
2. Return `(list 'cond (list 'neg? n) neg (list 'zero? n) zero :else pos)`.
3. The three branch forms are inserted as they are, unevaluated: only the one `cond` picks will run.
