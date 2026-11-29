Write a stateful plant registry. `plants` is an atom holding a map from names to plant maps, starting empty. `add-plant`
takes a plant map (with a `:name`) and adds it under its name, `remove-plant` takes a name and removes that entry, and
`find-plant` takes a name and returns the plant, or `nil`.
