`initial` is the state `{:temp 18 :target 21 :heating? false}`. Write `update-state`, which takes a state and an event (a vector) and returns the new state.
`[:set-target n]` sets `:target` to `n`. `[:tick]` sets `:heating?` to true when `:temp` is below `:target` (otherwise false); then `:temp` goes up by one when heating and
down by one when not. Any other event leaves the state as it was.
