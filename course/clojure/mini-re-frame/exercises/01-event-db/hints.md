**Tools:** `swap!` with extra arguments, `get`, `first`, `when-not`, `throw`, `ex-info`.

```clojure
(def a (atom {:n 0}))
(swap! a (fn [db event] (update db :n + (second event))) [:add 5])     ; the function gets the db and the extra argument
@a                                                                      ; => {:n 5}
(throw (ex-info (str "no handler for " :nope) {}))
```

## Steps

1. `reg-event-db`: `(swap! db-handlers assoc id handler)`.
2. In `dispatch!`, `f` is `(get @db-handlers (first event))`.
3. If `f` is nil, throw.
4. Otherwise `(swap! app-db f event)` calls `(f db event)`. Then return `nil`.
