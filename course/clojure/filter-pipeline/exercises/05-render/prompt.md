A **renderer** turns a frame into something to show. `ramp` is the string `" .:-=+*#%@"` (ten characters, from dark to bright) and `render-values` is defined: it turns a frame into a vector of rows of numbers (the first channel of each pixel). Write three things.

**`render-ascii`** takes a frame and returns a **vector of strings**, one for each row. In each row, every pixel becomes one character of `ramp`: the character at the index `(quot (* v 10) 256)`, where `v` is the **first channel** (the red number) of the pixel. So `0` gives the first character (a space) and `255` the last one, `@`.

**`renderers`** is a map `{:ascii render-ascii :values render-values}`.

**`render`** takes a renderer key and a frame, and calls the function that `renderers` has for that key, with the frame. An unknown key acts like `:ascii`.

```clojure example
(render-ascii [[[0 0 0] [255 0 0]] [[60 0 0] [200 0 0]]])
; => [" @" ":#"]

(render :values [[[0 0 0] [255 0 0]]])
; => [[0 255]]

(render :nope [[[0 0 0] [255 0 0]]])
; => [" @"]
```
