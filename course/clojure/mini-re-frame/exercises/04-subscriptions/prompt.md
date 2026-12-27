`app-db` (an atom with the state) and `sub-handlers` (an atom with a map from an id to a function) are defined. A **subscription** is a question about the state. Write two functions.

**`reg-sub`** takes an `id` (a keyword) and a function `(fn [db query] value)` and stores it in `sub-handlers` under the id.

**`subscribe`** takes a **query**, a vector such as `[:items-over 5]`. Its first item is the id; the whole query is passed on. It calls the registered function with the **current** value of `app-db` and the whole query, and returns the result. A query with an id that is not registered throws `(ex-info "no subscription for :nope" {...})`: the message is `"no subscription for "` followed by the id.

```clojure example
(do (reset! app-db {:items [3 8 10 1]})
    (reg-sub :items-over (fn [db [_ n]] (filterv #(> % n) (:items db))))
    (subscribe [:items-over 5]))
; => [8 10]

(do (reset! app-db {:items [3 8 10 1]})
    (subscribe [:items-over 2]))
; => [3 8 10]

(try (subscribe [:nope]) (catch Exception e (ex-message e)))
; => "no subscription for :nope"
```
