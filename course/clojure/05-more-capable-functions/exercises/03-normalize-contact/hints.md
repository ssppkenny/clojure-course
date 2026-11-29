**Tools:** `defmulti` names a multimethod and gives its dispatch function. `defmethod` adds an implementation: name,
dispatch value, parameters, body.

```clojure
(defn kind [x] (if (string? x) :text :other))

(defmulti shout kind)
(defmethod shout :text [x] (str x "!"))
(defmethod shout :other [x] "???")
```

## Steps

1. Write `(defmulti normalize-contact contact-format)`.
2. Add `(defmethod normalize-contact :pair [contact] ...)` building the map from `first` and `second`.
3. Add the `:standard` method: it just returns `contact`.
4. Add the `:alternative` method: build the map from `(:full-name contact)` and `(:mail contact)`.
