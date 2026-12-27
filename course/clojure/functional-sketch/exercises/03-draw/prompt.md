Write `draw-shapes`, which takes a state and returns a vector with one command `{:op :circle :x x :y y :r 5 :hue hue}` for each shape. Then write `draw`, which returns a vector that starts with the background command
`{:op :background :hue 240}` and continues with the commands of `draw-shapes`. A picture is a list of layers; the first is at the back.
