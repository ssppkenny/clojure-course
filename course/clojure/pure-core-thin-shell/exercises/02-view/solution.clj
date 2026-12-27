(defn view [{:keys [temp target heating?]}]
  [:div {:class "thermostat"}
   [:p "Now: " temp]
   [:p "Target: " target]
   [:p {:class (if heating? "on" "off")} (if heating? "Heating" "Idle")]])
