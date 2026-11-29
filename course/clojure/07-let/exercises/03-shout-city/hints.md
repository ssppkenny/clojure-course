**Tools:** `(if-let [name expr] then else)` binds `name` to the value of `expr` and uses that value as the condition of
an `if`. `(.toUpperCase s)` returns the upper-case version of a string.

```clojure
(if-let [n (:nickname person)]
  (.toUpperCase n)
  "NO NICKNAME")
```

## Steps

1. Define `shout-city` with one parameter, `person`.
2. Use `if-let` binding `city` to `(:city person)`.
3. The "then" leg is `(.toUpperCase city)` and the "else" leg is `"NOWHERE"`.
