**Tools:** inside a syntax-quoted template, a symbol ending in `#` becomes a unique generated symbol, the same
one everywhere in that template. That is how a macro can hold on to a value without capturing the caller's
own names.

```clojure
(defmacro with-twice [x]
  `(let [v# ~x]
     (+ v# v#)))
(let [v 100] (with-twice v))     ; => 200: the caller's v is not touched
```

## Steps

1. Define `my-or` with the parameters `[a b]`.
2. The body is a syntax-quoted `(let [v# ~a] (if v# v# ~b))`.
3. Evaluating `~a` once, in the `let`, is what stops it running twice.
