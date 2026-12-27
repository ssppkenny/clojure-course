**Tools:** `when-let`, `reset!`, `doseq` with destructuring `[k v]`, `dissoc`, `if-let`, `swap!`.

```clojure
(doseq [[k v] {:a 1 :b 2}] (println k v))
(dissoc {:db 1 :x 2} :db)             ; => {:x 2}
(if-let [f (get {:a inc} :a)] (f 1) :none)      ; => 2
```

## Steps

1. `reg-fx` is `(swap! fx-handlers assoc id f)`.
2. `do-effects!` starts with `(when-let [db (:db effects)] (reset! app-db db))`.
3. Then `(doseq [[k v] (dissoc effects :db)] ...)`.
4. Inside: `(if (= k :dispatch) (dispatch! v) (if-let [f (get @fx-handlers k)] (f v) (throw ...)))`.
