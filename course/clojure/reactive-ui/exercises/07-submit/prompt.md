Write `submit`. It takes the **app state** (a map with two keys: `:players`, a vector of player maps, and `:form`, the form map being filled in) and returns the new app state. `errors` and `empty-form` are defined; `empty-form` is `{:name "" :team "" :points 0}`.

- If the form has **no errors**: the new state has the form map added at the **end** of `:players`, and `:form` reset to `empty-form`.
- If the form **has errors**: return the app state as it is.

```clojure example
(submit {:players [{:name "A" :team "T" :points 1}]
         :form {:name "Bo" :team "Blue" :points 9}})
; => {:players
;     [{:name "A", :team "T", :points 1}
;      {:name "Bo", :team "Blue", :points 9}],
;     :form {:name "", :team "", :points 0}}

(submit {:players []
         :form {:name "" :team "Blue" :points 9}})
; => {:players [], :form {:name "", :team "Blue", :points 9}}
```
