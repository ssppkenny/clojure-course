**Tools:** `update`, `dissoc`, `contains?`, `if`.

```clojure
(update {:p {:a 1 :b 2}} :p dissoc :a)    ; => {:p {:b 2}}
(update {} :p dissoc :a)                  ; => {:p nil}      the trap: a new key appears
(contains? {:p 1} :p)                     ; => true
```

## Steps

1. Test first: `(if (contains? user :profile) ... user)`.
2. When the profile is there, the answer is `(update user :profile dissoc :phone)`.
3. When it is not, return `user` as it is.
