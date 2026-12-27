(defn mount! [state root render!]
  (let [draw (fn [value] (render! (html (expand [root value]))))]
    (add-watch state :mount (fn [_ _ _ new-value] (draw new-value)))
    (draw @state)
    nil))
