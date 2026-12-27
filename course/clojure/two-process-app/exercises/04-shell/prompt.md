`invoke` (it asks the backend) and `ui-update` are defined. Write `handle!`. It takes an **atom** `app` that holds the frontend state, and an **event**, and returns `nil`.

1. First it changes the atom with `ui-update` and the event: `(swap! app ui-update event)`.
2. Then, **only if the event is `[:load name]`** (its first item is `:load`), it asks the backend for the track: `(invoke :load-track {:name name})`, and changes the atom again with `ui-update` and the event `[:loaded response]`, where `response` is what `invoke` returned.

For any other event, only step 1 happens.

```clojure example
(let [app (atom {:status :idle :track nil :error nil})]
  (handle! app [:load "kick.wav"])
  @app)
; => {:status :ready,
;     :track {:name "kick.wav", :samples [0.1 0.9 0.8 0.2]},
;     :error nil}

(let [app (atom {:status :idle :track nil :error nil})]
  (handle! app [:load "nope.wav"])
  @app)
; => {:status :error, :track nil, :error "no such file: nope.wav"}

(let [app (atom {:status :idle :track nil :error nil})]
  (handle! app [:something]))
; => nil
```
