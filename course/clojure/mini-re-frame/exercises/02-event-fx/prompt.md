`app-db` (an atom with the state), `handlers` (an atom with the registry: a map from an id to a handler) and `do-effects!` are defined. `do-effects!` takes an **effects map** and, for now, only understands the key `:db`: it puts that value in `app-db`.

Handlers now return **effects**, a map, instead of a new db. Write three functions.

**`reg-event-fx`** takes an `id` and a handler `(fn [coeffects event] effects)`, and stores it in `handlers`. The `coeffects` is a map `{:db current-db}`.

**`reg-event-db`** takes an `id` and the simpler handler `(fn [db event] new-db)`. It wraps it into a function that returns `{:db new-db}` and registers that with `reg-event-fx`.

**`dispatch!`** takes an event (a vector). It finds the handler of its first item (if there is none: throw `ex-info` with the message `"no handler for :id"`, as before), calls it with `{:db @app-db}` and the event, gives the result to `do-effects!`, and returns `nil`.

```clojure example
(do (reset! app-db {:n 0})
    (reg-event-fx :bump (fn [{:keys [db]} [_ k]] {:db (update db :n + k)}))
    (dispatch! [:bump 3])
    @app-db)
; => {:n 3}

(do (reset! app-db {:n 0})
    (reg-event-db :bump2 (fn [db [_ k]] (update db :n + k)))
    (dispatch! [:bump2 4])
    @app-db)
; => {:n 4}

(try (dispatch! [:nope]) (catch Exception e (ex-message e)))
; => "no handler for :nope"
```
