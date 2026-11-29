**Tools:** after the fields of a `defrecord`, write the protocol's name and then the methods, like `defn`s without the
`defn`. The first parameter of each method is the record itself. Inside, the record's fields are available by name.

```clojure
(defprotocol Speaker (speak [this]))
(defrecord Parrot [name]
  Speaker
  (speak [this] (str name " says hello")))
(speak (->Parrot "Polly"))     ; => "Polly says hello"
```

## Steps

1. Write `(defrecord Dog [name tricks]` and then the line `Describable`.
2. `label`: `(label [this] (str "Dog: " name))`.
3. `summary`: `(summary [this] (str name " knows " (count tricks) " tricks"))`.
