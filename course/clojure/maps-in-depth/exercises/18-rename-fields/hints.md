**Tools:** `set/rename-keys`.

```clojure
(set/rename-keys {:a 1 :b 2} {:a :x :b :y})   ; => {:x 1, :y 2}
(set/rename-keys {:a 1} {:zzz :q})            ; => {:a 1}        a name that is not there is ignored
```

## Steps

1. Write the rename map: `{:fname :first-name :lname :last-name}`. Old name on the left, new name on the right.
2. `(set/rename-keys row rename-map)`.
