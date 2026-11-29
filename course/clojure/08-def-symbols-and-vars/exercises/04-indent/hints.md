**Tools:** `^:dynamic` before the var's name makes it usable in `binding`. By convention dynamic vars are named with `*`
at both ends. `binding` temporarily gives vars new values while its body runs. `(apply str (repeat n " "))` makes `n`
spaces.

```clojure
(def ^:dynamic *shout* false)
(defn say [s] (println (if *shout* (str s "!") s)))
(binding [*shout* true] (say "hi"))    ; prints hi!
```

## Steps

1. Write `(def ^:dynamic *indent* 0)`.
2. Define `show` with one parameter, `text`.
3. Print `(str (apply str (repeat *indent* " ")) text)` with `println`.
