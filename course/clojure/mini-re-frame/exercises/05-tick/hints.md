**Tools:** destructuring `{:keys [db]}`, `dec`, `if`, `<=`, `assoc`.

```clojure
(let [{:keys [db]} {:db {:t 3}}] (dec (:t db)))          ; => 2
```

## Steps

1. `t` is `(dec (:time-remaining db))`.
2. `(if (<= t 0) {:dispatch [:complete-session]} {:db (assoc db :time-remaining t)})`.
