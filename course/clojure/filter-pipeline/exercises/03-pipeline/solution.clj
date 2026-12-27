(defn apply-pipeline [steps frame]
  (reduce (fn [fr {:keys [filter params]}]
            (let [make (get filters filter)]
              (when-not make (throw (ex-info (str "unknown filter " filter) {})))
              (map-pixels (make params) fr)))
          frame
          steps))
