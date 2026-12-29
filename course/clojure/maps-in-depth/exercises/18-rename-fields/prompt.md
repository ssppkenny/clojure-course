`clojure.set` is available as `set/`. Write `rename-fields`. It takes `row`, a **map** that may have the keys `:fname` and `:lname`, and returns a map in which `:fname` is called `:first-name` and `:lname` is called `:last-name`, with the same values. All other keys stay. A name that is not there is simply skipped.

`set/rename-keys` takes the map and then a **map from old key to new key**: `(set/rename-keys row {:old :new})`.

```clojure example
(rename-fields {:fname "Ann" :lname "Lee" :age 30})
; => {:first-name "Ann", :last-name "Lee", :age 30}

(rename-fields {:age 30})
; => {:age 30}

(set/rename-keys {:a 1 :b 2} {:a :x})
; => {:x 1, :b 2}
```
