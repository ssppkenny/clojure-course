This is the only place that knows about pictures. Write `element`, which turns one command into a hiccup vector: `:background` into `[:rect {:width 100 :height 100 :fill "hsl(H,50%,20%)"}]`, `:circle` into
`[:circle {:cx x :cy y :r r :fill "hsl(H,80%,60%)"}]` and `:line` into `[:line {:x1 .. :y1 .. :x2 .. :y2 .. :stroke "white"}]` (H is the `:hue` of the command; write it with `str`, with no spaces: `"hsl(240,50%,20%)"`). Then write
`->svg`, which takes a vector of commands and returns `[:svg {:viewBox "0 0 100 100"} ...elements]`.
