Add a watch with the key `:recorder` to the `temperature` atom. Each time the temperature **changes**, it appends
`[old new]` to the `changes` atom. Setting the temperature to the value it already has is not a change, so nothing is
recorded then.
