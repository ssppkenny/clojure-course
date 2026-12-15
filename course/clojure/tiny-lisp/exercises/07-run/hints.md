**Tools:** `read-string` turns text into data.

```clojure
(read-string "(+ 1 2)")    ; => (+ 1 2)
```

## Steps

1. Read the text.
2. Evaluate the result with `primitives` as the environment.
