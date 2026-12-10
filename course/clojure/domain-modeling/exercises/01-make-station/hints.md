**Tools:** `& {:keys [...] :or {...}}` takes keyword options with defaults. `->Station` is the record's factory function.
`(throw (ex-info message data))` refuses bad input.

```clojure
(defn make-lamp [id & {:keys [watts] :or {watts 40}}]
  {:id id :watts watts})
```

## Steps

1. The parameters are `[id name & {:keys [capacity bikes] :or {capacity 10 bikes #{}}}]`.
2. If `(> (count bikes) capacity)`, throw `(ex-info "station over capacity" {:id id})`.
3. Otherwise return `(->Station id name capacity bikes)`.
