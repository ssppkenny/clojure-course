**Tools:** `(read-string s)` reads the first Clojure value in the string `s` and returns it as data.
Lists come back as lists (unevaluated), vectors as vectors, `42` as a number.

```clojure
(read-string "[1 :a \"b\"]")     ; => [1 :a "b"]
(read-string "(inc 1)")          ; => (inc 1), a list, not 2
```

## Steps

1. Define `parse` with one parameter, the string.
2. Its body is `(read-string s)`.
