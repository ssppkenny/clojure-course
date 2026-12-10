**Tools:** `reduce` over the order, carrying the system. For each name `k`, take the component, `assoc` in each dependency
from the system being built (`(select-keys system (deps k))` gives exactly those), `start` it, and put it back with `assoc`.

```clojure
(merge {:name :web} (select-keys {:db 1 :cache 2 :x 3} [:db :cache]))   ; => {:name :web, :db 1, :cache 2}
```

## Steps

1. `start-system`: `(reduce (fn [sys k] (assoc sys k (start (merge (sys k) (select-keys sys (deps k)))))) system (start-order deps))`.
2. `stop-system`: `reduce` over `(reverse (start-order deps))`, with `(update sys k stop)`.
