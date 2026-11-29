**Tools:** `when` is an `if` without an else leg, and it allows several expressions in its body. It returns `nil` when
the condition is not truthy.

```clojure
(when (> 3 2)
  (println "one")
  (println "two"))
```

## Steps

1. Define `open-sign` with one parameter.
2. Use `when` with `open?` as the condition.
3. Put the two `println` calls in the body of the `when`. You don't need `do`.
