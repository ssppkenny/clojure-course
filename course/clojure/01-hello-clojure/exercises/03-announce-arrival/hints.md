**Tools:** `println` prints all its arguments, with a space between them, and a newline at the end.

```clojure
(defn wave-at [name]
  (println "Waving at" name))
```

## Steps

1. Use `defn` with the name `announce-arrival` and one parameter.
2. Call `println` with the string `"Arriving at"` and the parameter.
3. You don't need to add the space yourself: `println` does it.
