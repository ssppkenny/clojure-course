Write `bump-count`, which takes a map like `{:name "visitors" :count 100}` and returns a new map with `:count` one
higher. Then write `bump-visits`, which takes a map like `{:name "Cafe" :stats {:visits 100}}` and does the same for
the nested `:visits`. Use `update` and `update-in` with `inc`.
