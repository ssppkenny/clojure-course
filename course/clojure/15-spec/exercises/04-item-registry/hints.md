**Tools:** `(s/def :some.ns/name spec)` registers a spec in the global registry under a namespaced keyword.
`(s/keys :req-un [:some.ns/a :some.ns/b])` is a spec for a map that has the **unqualified** keys `:a` and `:b`, whose
values are checked against the specs registered under `:some.ns/a` and `:some.ns/b`.

```clojure
(s/def :pet/name string?)
(s/def :pet/legs pos-int?)
(s/def :pet/pet (s/keys :req-un [:pet/name :pet/legs]))
(s/valid? :pet/pet {:name "Rex" :legs 4})      ; => true
```

## Steps

1. Write the two `s/def`s for the name and the price.
2. Then `(s/def :shop/item (s/keys :req-un [...]))` listing the two qualified keywords.
3. The keys in the map you validate are unqualified: `:name`, not `:shop.item/name`.
