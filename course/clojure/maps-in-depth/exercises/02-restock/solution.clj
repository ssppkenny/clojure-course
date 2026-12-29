(defn restock [inv item n]
  (update inv item (fnil + 0) n))
