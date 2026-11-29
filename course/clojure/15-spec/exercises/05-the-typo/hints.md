**Tools:** `s/keys` looks up each of its keys in the spec registry. A key with **no** spec registered is accepted with any
value, and nothing warns you. `(s/explain spec value)` prints what fails to match, and `(s/registry)` is the map of
everything registered.

```clojure
(s/def :demo/size int?)
(s/valid? (s/keys :req-un [:demo/sise]) {:sise "big"})   ; => true, because of the typo
```

## Steps

1. Run the validation and see that it says `true`.
2. Compare the keywords in the `s/keys` list with the ones registered by the `s/def`s above it.
3. One of the registered names is misspelled: `pricee` instead of `price`.
