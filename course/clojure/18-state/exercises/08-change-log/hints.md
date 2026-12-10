**Tools:** `(add-watch ref key (fn [key ref old new] ...))` calls the function after every update, with the old and the new
value. The watch runs even when the value didn't change, so compare `old` and `new` yourself.

```clojure
(add-watch a :print (fn [_ _ old new] (println old "->" new)))
```

## Steps

1. Write `(add-watch temperature :recorder (fn [_ _ old new] ...))`.
2. In the function, `(when (not= old new) (swap! changes conj [old new]))`.
