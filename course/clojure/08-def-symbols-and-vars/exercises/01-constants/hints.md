**Tools:** `def` binds a name to a value, and the name can then be used in other definitions and in functions. `count`
gives the length of a string. `<=` accepts several arguments and checks that they are in order.

```clojure
(def MAX 5)
(defn small? [s] (<= (count s) MAX))
(<= 1 3 5)    ; => true
```

## Steps

1. Write the two `def`s first: the function below can only use names that already exist.
2. Define `valid-password-length?` with one parameter.
3. Use `(<= MIN-PASSWORD (count password) MAX-PASSWORD)`.
