**Tools:** `(s/int-in lo hi)` is a spec for integers from `lo` up to, but not including, `hi`. `:opt-un` in `s/keys` lists
optional unqualified keys: they may be absent, but if present their values are checked.

```clojure
(s/def :pet/age (s/int-in 0 30))
(s/def :pet/nick string?)
(s/def :pet/pet (s/keys :req-un [:pet/age] :opt-un [:pet/nick]))
```

## Steps

1. Register the recipient (`string?`), the subject (`string?`) and the priority (`(s/int-in 1 6)`) under the `:mail/...` names.
2. Register `:mail/message` as `(s/keys :req-un [... to ... subject] :opt-un [... priority])`.
3. Use the fully qualified keywords in the key lists.
