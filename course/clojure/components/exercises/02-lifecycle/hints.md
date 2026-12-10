**Tools:** a record can implement a protocol in its definition. `start` and `stop` return a new record with `assoc`, rather
than changing anything. `some?` is true for anything that isn't `nil`.

```clojure
(defrecord Lamp [watts on]
  Lifecycle
  (start [this] (assoc this :on (atom true)))
  (stop [this] (assoc this :on nil)))
```

## Steps

1. After `(defrecord Counter [name hits]`, add `Lifecycle` with `(start [this] (assoc this :hits (atom 0)))` and `(stop [this] (assoc this :hits nil))`.
2. `hit!` is `(swap! (:hits c) inc)`.
3. `running?` is `(some? (:hits c))`.
