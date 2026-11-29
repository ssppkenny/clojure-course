**Tools:** a keyword used as a function looks itself up in a map: `(:name pet)`. `str` joins values into one string.

```clojure
(defn label [pet]
  (str (:name pet) " has " (:legs pet) " legs"))
```

## Steps

1. Define `describe` with one parameter, the plant.
2. Look up the name and the light with the keywords as functions.
3. Join the name, the text `": "` and the light with `str`.
