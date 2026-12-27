A shape is a map `{:x :y :dx :dy :hue}` in a square of side 100. Write `update-shape`, which moves a shape one step (`:x` grows by `:dx`, `:y` by `:dy`) and **wraps round** the square: a shape that goes off one side comes back on the other.
Use `mod`, which also works for negative numbers. Keep the other keys.
