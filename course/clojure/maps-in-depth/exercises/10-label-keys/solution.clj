(defn label-keys [m]
  (update-keys m (comp str/upper-case name)))
