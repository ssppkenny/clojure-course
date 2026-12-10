**Tools:** `^String` in front of a parameter name tells the compiler its class. That works in the parameters of an `fn`
as well as a `defn`.

```clojure
(fn [^String s] (.toUpperCase s))
```

## Steps

1. The method call is inside the anonymous function, so the hint goes there.
2. Change `(fn [s] (.length s))` to `(fn [^String s] (.length s))`.
