**Tools:** a fixture is a function that takes the test as a function of no arguments and calls it. `(use-fixtures :each f)`
registers it for every test in the namespace. `try` with `finally` cleans up even when the test fails.

```clojure
(defn with-logging [run-test]
  (println "before")
  (try (run-test) (finally (println "after"))))
```

## Steps

1. Define `(defn with-empty-basket [run-test] ...)`.
2. Inside: `(reset! basket [])`, then `(try (run-test) (finally (reset! basket [])))`.
3. Register it with `(use-fixtures :each with-empty-basket)`.
