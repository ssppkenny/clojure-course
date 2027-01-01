`clojure.string` is available as `str/`. This time you do not write a function with `defn`. You define a **value**: `clean`, a **transducer** made with `comp`. It has three steps, in this order:

1. `str/trim` each string (remove spaces at both ends),
2. **remove** the strings that are now empty (`str/blank?` is true for them),
3. turn each string into lower case (`str/lower-case`).

The tests then use the **same** `clean` three ways: into a vector, into a set, and counted. That is the point of a transducer: the steps are written once, and the result is chosen by the runner.

```clojure example
(into [] clean ["  Ann " "" "BO" "   " "ann"])
; => ["ann" "bo" "ann"]

(into #{} clean ["  Ann " "" "BO" "   " "ann"])
; => #{"ann" "bo"}

(into [] clean [" " ""])
; => []
```
