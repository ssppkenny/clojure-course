`app-db` is an **atom** that holds the state (a map), and `db-handlers` is an atom that holds a **map from an event id to a handler**. Write two functions.

**`reg-event-db`** takes an `id` (a keyword) and a `handler`, a function `(fn [db event] new-db)`, and stores the handler in `db-handlers` under that id. It does not need to return anything.

**`dispatch!`** takes an **event**, which is a vector such as `[:add 5]`. Its first item (`:add`) is the id; the whole vector is passed to the handler. `dispatch!` finds the handler of the id and applies it to the atom with `swap!`: the handler gets the current db and the whole event, and what it returns is the new db.
If no handler is registered for the id, it throws `(ex-info "no handler for :nope" {...})`: the message is `"no handler for "` followed by the id. When it works, `dispatch!` returns `nil`.

The handler below takes the second item of the event with the destructuring `[_ k]`:

```clojure example
(do (reset! app-db {:n 0})
    (reg-event-db :add (fn [db [_ k]] (update db :n + k)))
    (dispatch! [:add 5])
    (dispatch! [:add 2])
    @app-db)
; => {:n 7}

(try (dispatch! [:nope]) (catch Exception e (ex-message e)))
; => "no handler for :nope"
```
