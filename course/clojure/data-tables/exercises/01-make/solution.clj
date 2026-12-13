(defn inventory [names counts]
  (tc/dataset {:item names :count counts}))
