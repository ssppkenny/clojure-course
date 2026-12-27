(defn animate [mode times tiles mouse cols]
  (mapv #(render-frame (frame mode % tiles mouse) cols) times))
