(defn start! [init update-fn view-fn render!]
  (let [state (atom init)]
    (add-watch state :render (fn [_ _ _ new-state] (render! (view-fn new-state))))
    (render! (view-fn init))
    (fn [event]
      (swap! state update-fn event)
      nil)))
