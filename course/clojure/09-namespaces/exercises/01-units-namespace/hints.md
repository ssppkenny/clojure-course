**Tools:** `(ns name)` creates a namespace, with no quote on the name, and makes it the current one. Everything you `def`
afterwards goes into it.

```clojure
(ns zoo)
(def lions 3)
(defn feed [n] (* n lions))
```

## Steps

1. Start with `(ns units)`.
2. Then `(def inches-per-foot 12)`.
3. Then `defn` `feet->inches` with one parameter, using `inches-per-foot`.
