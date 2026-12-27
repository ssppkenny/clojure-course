**Tools:** destructuring `{:keys [name team points]}`, vectors, a map as the attributes.

```clojure
(let [{:keys [a b]} {:a 1 :b 2}] [a b])        ; => [1 2]
[:p "Oslo" " - " 12]                           ; => [:p "Oslo" " - " 12]
```

## Steps

1. Take `name`, `team` and `points` out of the player in the argument list.
2. Write the `:div` vector with the attribute map `{:class "card"}` second.
3. Inside it, the `:h3` with the name and the `:p` with the parts `team`, `" - "`, `points`, `" points"`.
