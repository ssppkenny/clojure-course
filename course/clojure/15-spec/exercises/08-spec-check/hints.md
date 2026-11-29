**Tools:** ``(st/check `f)`` generates arguments from the `:args` spec, calls `f`, and checks the `:ret` and `:fn` specs.
It returns a collection of results, and a result with a `:failure` entry means a failing case was found (with a shrunk
example). `str` joins strings.

```clojure
(defn greet [person] (str "Hello " (:name person)))
```

## Steps

1. Look at the `:fn` check in the spec: the return value must contain the price.
2. The function only uses the name. It has to put the price in the string, too.
3. Add `" "` and `(:price item)` to the `str` call.
