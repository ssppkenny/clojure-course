Write `match-pattern`. It takes three things: a **pattern** (a map), a **fact** (a map) and the **bindings** so far (a map from variables to values). It returns the **new bindings** (a map) when the fact matches the pattern, or `nil` when it does not.

Go through the keys of the pattern. For each key `k` with the value `v` in the pattern:

- If the fact has **no** key `k`: no match.
- If `v` is a **variable** (a keyword that starts with `?`, such as `:?p`; `(variable? v)` tests it): if the variable is **not bound yet**, bind it to the value that the fact has under `k`. If it **is** bound already, the value in the fact must be **equal** to it, or there is no match.
- Otherwise `v` is a **constant**: the value in the fact must be equal to it, or there is no match.

The fact may have more keys than the pattern: they are ignored. The result keeps the old bindings and adds the new ones. Notice that `{}` (an empty map) is a **successful** match with nothing to remember, and only `nil` means "no match".

```clojure example
(match-pattern {:type :purchase :person :?p :items :?n}
               {:type :purchase :person "Ann" :items 12}
               {})
; => {:?p "Ann", :?n 12}

(match-pattern {:type :purchase} {:type :purchase :items 3} {})
; => {}

(match-pattern {:type :membership :person :?p} {:type :purchase :person "Ann"} {})
; => nil

(match-pattern {:person :?p} {:person "Ann"} {:?p "Bob"})
; => nil

(match-pattern {:person :?p} {:person "Ann"} {:?q 1})
; => {:?q 1, :?p "Ann"}
```
