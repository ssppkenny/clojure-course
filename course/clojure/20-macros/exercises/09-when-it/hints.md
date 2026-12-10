**Tools:** Syntax quote adds a namespace to every bare symbol, so `` `(let [it ...]) `` would produce `(let [user/it ...])`,
and `let` refuses a qualified name. `~'it` stops that: it unquotes the quoted symbol `it` and inserts it as it is.

```clojure
`(let [~'it 1] ~'it)     ; => (clojure.core/let [it 1] it)
```

## Steps

1. Take `[test & body]` as the parameters.
2. Bind the result once: `` `(let [~'it ~test] ...) ``.
3. Inside, use `(when ~'it ~@body)`.
