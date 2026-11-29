**Tools:** `& body` collects the remaining forms into a sequence. `~@body` splices them into the template
**without** extra parentheses, where `~body` would insert the whole sequence as one list.

```clojure
(defmacro do-twice [& body]
  `(do ~@body ~@body))
(do-twice (println "a") (println "b"))    ; a b a b
```

## Steps

1. Define `unless` with the parameters `[test & body]`.
2. The body of the macro is a syntax-quoted `(when (not ~test) ...)`.
3. Inside it write `~@body`, so that all the body forms are spliced in.
