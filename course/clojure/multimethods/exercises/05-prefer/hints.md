**Tools:** `(prefer-method multi preferred-value other-value)` says which method wins when both match.

```clojure
(prefer-method travel ::plane ::boat)
```

## Steps

1. Run the code to see the error message.
2. Before the call, add `(prefer-method moves :zoo/flyer :zoo/mammal)`.
