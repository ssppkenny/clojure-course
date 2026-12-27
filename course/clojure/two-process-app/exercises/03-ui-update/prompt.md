The **frontend state** is a map `{:status :idle :track nil :error nil}`: `:status` is `:idle`, `:loading`, `:ready` or `:error`; `:track` holds the loaded track; `:error` holds an error message (a string). Write `ui-update`. It takes the state and an **event** (a vector) and returns the new state:

- `[:load name]`: `:status` becomes `:loading` and `:error` becomes `nil`.
- `[:loaded response]`: the `response` is what `invoke` returned, a map. If it has `:ok`: `:status` becomes `:ready`, `:track` becomes the value of `:ok`, and `:error` becomes `nil`. If it has `:error`: `:status` becomes `:error`, `:track` becomes `nil`, and `:error` becomes the message.
- any other event: nothing changes.

```clojure example
(ui-update {:status :idle :track nil :error nil} [:load "kick.wav"])
; => {:status :loading, :track nil, :error nil}

(ui-update {:status :loading :track nil :error nil} [:loaded {:ok {:name "kick.wav" :samples [0.1 0.9]}}])
; => {:status :ready,
;     :track {:name "kick.wav", :samples [0.1 0.9]},
;     :error nil}

(ui-update {:status :loading :track nil :error nil} [:loaded {:error "no such file: x.wav"}])
; => {:status :error, :track nil, :error "no such file: x.wav"}

(ui-update {:status :idle :track nil :error nil} [:something])
; => {:status :idle, :track nil, :error nil}
```
