The whole app state is a map `{:players [...] :form {...}}`. `errors` and `empty-form` (`{:name "" :team "" :points 0}`) are defined. Write `submit`, which takes this map and returns the new one. If the form has no errors, add the form map to the **end** of `:players` and reset `:form` to `empty-form`.
If it has errors, return the map unchanged.
