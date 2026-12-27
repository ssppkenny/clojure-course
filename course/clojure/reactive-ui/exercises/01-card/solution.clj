(defn player-card [{:keys [name team points]}]
  [:div {:class "card"} [:h3 name] [:p team " - " points " points"]])
