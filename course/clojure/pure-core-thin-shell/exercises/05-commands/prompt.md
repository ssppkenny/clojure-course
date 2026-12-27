Write `commands`. It takes an **old state** and a **new state** (two maps) and returns a **vector of commands**. A command is itself a vector: `[:heater :on]` or `[:heater :off]`. The function only compares the `:heating?` of the two states:

- if `:heating?` is the same in both, the result is the empty vector `[]`;
- if it was `false` and is now `true`, the result is a vector with one command: `[[:heater :on]]`;
- if it was `true` and is now `false`, the result is `[[:heater :off]]`.

The core only *says* what must happen. The shell is the part that will really switch the heater.

```clojure example
(commands {:heating? false} {:heating? true})
; => [[:heater :on]]

(commands {:heating? true} {:heating? false})
; => [[:heater :off]]

(commands {:heating? true} {:heating? true})
; => []
```
