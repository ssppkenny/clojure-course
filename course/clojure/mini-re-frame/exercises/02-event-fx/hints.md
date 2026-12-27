**Tools:** `swap!` with `assoc`, destructuring `{:keys [db]}`, `fn`, `throw`, `ex-info`.

```clojure
(let [{:keys [db]} {:db {:n 1}}] db)        ; => {:n 1}
```

## Steps

1. `reg-event-fx`: `(swap! handlers assoc id f)`.
2. `reg-event-db`: `(reg-event-fx id (fn [{:keys [db]} event] {:db (f db event)}))`.
3. `dispatch!`: find `f`; throw if it is nil; `(do-effects! (f {:db @app-db} event))`; return nil.
