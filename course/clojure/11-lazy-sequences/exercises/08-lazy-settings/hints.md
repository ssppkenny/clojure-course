**Tools:** `(delay body)` doesn't run the body until the value is first asked for with `@` (or `force`), and then remembers
the result. `realized?` tells whether that has happened yet.

```clojure
(def d (delay (+ 1 2)))
(realized? d)    ; => false
@d               ; => 3
```

## Steps

1. Wrap the call: `(def settings (delay (load-settings)))`.
2. `settings` is now a delay, not a map. In `theme`, look inside it with `@settings`.
