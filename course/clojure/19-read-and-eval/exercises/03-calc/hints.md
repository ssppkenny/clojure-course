**Tools:** `read-string` turns text into data, and `eval` turns data into a result. Together they are
two thirds of a REPL: read, evaluate, print.

```clojure
(eval (read-string "(* 6 7)"))     ; => 42
```

## Steps

1. Define `calc` with one parameter, the string.
2. Read the string with `read-string`.
3. Evaluate the result with `eval`.
