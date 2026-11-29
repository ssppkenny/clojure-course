**Tools:** `(require '[clojure.edn :as edn])` loads the EDN reader (write the `require` as its own form, above
the function). `(edn/read-string s)` reads plain data and refuses the code-running syntax.

```clojure
(require '[clojure.edn :as edn])
(edn/read-string "{:a [1 2]}")     ; => {:a [1 2]}
```

## Steps

1. Write the `require` first, with an alias such as `edn`.
2. Define `safe-read` with one parameter.
3. Its body is `(edn/read-string s)`.
