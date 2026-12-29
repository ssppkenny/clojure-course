Write `index-by`. It takes `f`, a **function**, and `items`, a **sequence of anything**. It returns a **map** whose keys are `(f item)` and whose values are the items themselves, so that you can find an item by its key without searching. If two items give the same key, the **last** one wins.

Build it from two lists: the keys `(map f items)` and the values `items`, and pair them up with `zipmap`: `(zipmap keys values)`, the **keys first**.

```clojure example
(index-by :id [{:id 1 :n "a"} {:id 2 :n "b"}])
; => {1 {:id 1, :n "a"}, 2 {:id 2, :n "b"}}

(index-by first ["apple" "avocado" "bean"])
; => {\a "avocado", \b "bean"}

(zipmap [:a :b] [1 2])
; => {:a 1, :b 2}
```
