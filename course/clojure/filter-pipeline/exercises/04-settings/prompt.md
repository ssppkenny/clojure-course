The **settings** of the app are a map `{:steps [...] :renderer :ascii}`: a vector of steps (as in the last exercise) and the name of a renderer. `presets` is defined: a map from a name to a vector of steps (`:noir` and `:negative`). Write `update-settings`. It takes the settings and an **event** (a vector) and returns the **new settings**. The first item of the event says what happened:

- `[:preset name]`: `:steps` is replaced by the steps of that preset. If there is no such preset, nothing changes.
- `[:param idx k v]`: in the step at position `idx` of `:steps` (counted from 0), the parameter `k` of its `:params` map is set to `v`. (If the step has no `:params` yet, it gets one.)
- `[:renderer r]`: `:renderer` is set to `r`.
- any other event: nothing changes.

```clojure example
(update-settings {:steps [] :renderer :ascii} [:preset :negative])
; => {:steps [{:filter :invert}], :renderer :ascii}

(update-settings {:steps [{:filter :grayscale} {:filter :threshold :params {:level 128}}] :renderer :ascii}
                 [:param 1 :level 200])
; => {:steps
;     [{:filter :grayscale} {:filter :threshold, :params {:level 200}}],
;     :renderer :ascii}

(update-settings {:steps [] :renderer :ascii} [:renderer :values])
; => {:steps [], :renderer :values}

(update-settings {:steps [] :renderer :ascii} [:preset :nope])
; => {:steps [], :renderer :ascii}
```
