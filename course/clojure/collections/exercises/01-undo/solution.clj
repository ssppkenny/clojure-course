(defn last-action [history]
  (peek history))

(defn undo [history]
  (if (empty? history)
    history
    (pop history)))
