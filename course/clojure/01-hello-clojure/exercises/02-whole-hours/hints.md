**Tools:** `/` gives a ratio when the division is not exact, and `quot`
(quotient) gives the whole part.

```clojure
(/ 8 3)       ; => 8/3
(quot 8 3)    ; => 2
```

## Steps

1. Use `defn` with the name `whole-hours` and one parameter, for example `minutes`.
2. There are 60 minutes in an hour.
3. Divide with `quot`, not `/`, so that 150 minutes is `2` and not `5/2`.
