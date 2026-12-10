**Tools:** an index map is a function of its keys: `(riders "r1")` is the rider with id `"r1"`. Destructuring takes the ids
out of a rental. `mapv` builds the vector.

```clojure
(let [{:keys [rider]} {:rider "r1"}] rider)    ; => "r1"
```

## Steps

1. Use `(mapv (fn [{:keys [rider bike minutes]}] ...) rentals)`.
2. Inside, build `{:name (:name (riders rider)) :model (:model (bikes bike)) :minutes minutes}`.
