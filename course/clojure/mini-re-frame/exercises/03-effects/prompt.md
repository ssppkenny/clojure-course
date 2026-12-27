`dispatch!`, `reg-event-fx`, `reg-event-db` and the three registries `app-db`, `handlers` and `fx-handlers` (an atom with a map from an effect id to an effect handler) are defined. Write two functions.

**`reg-fx`** takes an `id` (a keyword) and an **effect handler**, a function `(fn [value] ...)` that really does something, and stores it in `fx-handlers` under the id.

**`do-effects!`** takes an **effects map**, for example `{:db {...} :dispatch [:inc] :log "hi"}`. It does the effects, in this order:

1. if the map has `:db`, it puts that value in `app-db`;
2. then, for each other key: `:dispatch` calls `(dispatch! value)`; any other key calls the effect handler that `reg-fx` registered for it, with the value;
3. if there is no handler for a key, it throws `(ex-info "no effect handler for :nope" {...})`: the message is `"no effect handler for "` followed by the key.

It does not need to return anything useful.

```clojure example
(do (reset! app-db {})
    (do-effects! {:db {:n 1}})
    @app-db)
; => {:n 1}

(let [log (atom [])]
  (reg-fx :log (fn [v] (swap! log conj v)))
  (do-effects! {:log "hi"})
  (do-effects! {:log "there"})
  @log)
; => ["hi" "there"]

(do (reset! app-db {:n 0})
    (reg-event-db :inc (fn [db _] (update db :n inc)))
    (do-effects! {:dispatch [:inc]})
    @app-db)
; => {:n 1}

(try (do-effects! {:nope 1}) (catch Exception e (ex-message e)))
; => "no effect handler for :nope"
```
