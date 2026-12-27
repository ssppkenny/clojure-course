(defn controls [{:keys [running? epoch history]}]
  (let [last-acc (peek history)
        pct (if last-acc (format "%d%%" (long (Math/round (* 100.0 last-acc)))) "-")]
    [:div {:class "trainer"}
     [:button {:disabled running?} "Start"]
     [:button {:disabled (not running?)} "Stop"]
     [:p (str "Epoch " epoch ", accuracy " pct)]]))
