`defaults` is already defined for you: the **map** `{:theme :light :font 12 :lang "en"}`. Write `with-defaults`. It takes `choices`, a **map** of what the user has chosen (it may be empty, or even `nil` when nothing has been saved yet), and returns a map that has **all** the default entries, except where `choices` says something different. Keys in `choices` that have no default are kept too.

`merge` is the tool: in `(merge a b)` the **later** map wins. So the order of the two arguments is the whole exercise.

```clojure example
(with-defaults {:font 16})
; => {:theme :light, :font 16, :lang "en"}

(with-defaults {:theme :dark :beta true})
; => {:theme :dark, :font 12, :lang "en", :beta true}

(with-defaults nil)
; => {:theme :light, :font 12, :lang "en"}

(merge {:a 1} {:a 2})
; => {:a 2}
```
