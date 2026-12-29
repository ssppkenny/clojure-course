**Tools:** `update`, `fnil`, `+`.

```clojure
(update {:a 1} :a + 10)            ; => {:a 11}       extra arguments go after the old value
((fnil + 0) nil 5)                 ; => 5             nil is replaced by 0
(update {} :a (fnil + 0) 5)        ; => {:a 5}
```

## Steps

1. The call is `(update map key f arg)`: here the map is `inv`, the key is `item`, and `n` is the extra argument.
2. For `f` you need "plus, but nil counts as 0". That is `(fnil + 0)`.
3. Put them together: `(update inv item (fnil + 0) n)`.
