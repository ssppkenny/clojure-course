**Tools:** `(defrecord Name [field1 field2])` defines the type and two factory functions: `->Name` takes the field values
in order, `map->Name` takes a map with the field names as keyword keys.

```clojure
(defrecord Pet [name legs])
(def rex (->Pet "Rex" 4))
(def tweety (map->Pet {:name "Tweety" :legs 2}))
```

## Steps

1. Start with the `defrecord`: name, then the field vector.
2. `fern` is `(->Plant "Fern" "shade" 40)`.
3. `cactus` is `map->Plant` with a map: `{:name ... :light ... :height ...}`.
