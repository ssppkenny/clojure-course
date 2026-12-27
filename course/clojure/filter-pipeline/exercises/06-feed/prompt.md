`apply-pipeline`, `update-settings` and `render` are defined. A **feed** is a sequence of **items**, each a map `{:frame f :events [...]}`: one frame (an image), and the vector of UI events that happened just before it. Write `process-feed`. It takes the **starting settings** and a **feed**, and returns a **vector with one result for each frame**, in order.

For each item, in order:

1. apply its events to the settings, one after the other, with `update-settings`;
2. process the frame with the `:steps` of the new settings (`apply-pipeline`) and draw it with the `:renderer` of the new settings (`render`). The result goes into the output vector.

The settings that an item ends with are the settings that the next item **starts** with, so a change stays until another change.

```clojure example
(let [frame [[[0 0 0] [255 255 255]]]]
  (process-feed {:steps [] :renderer :values}
                [{:frame frame :events []}
                 {:frame frame :events [[:preset :negative]]}
                 {:frame frame :events [[:renderer :ascii]]}]))
; => [[[0 255]] [[255 0]] ["@ "]]
```
