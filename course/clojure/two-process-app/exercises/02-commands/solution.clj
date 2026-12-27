(def commands
  {:list-tracks (fn [_] (vec (sort (keys disk))))
   :load-track (fn [{:keys [name]}]
                 (if-let [samples (get disk name)]
                   {:name name :samples samples}
                   (throw (ex-info (str "no such file: " name) {}))))
   :info (fn [{:keys [name]}]
           (if-let [samples (get disk name)]
             {:name name :length (count samples) :peak (apply max (map #(Math/abs (double %)) samples))}
             (throw (ex-info (str "no such file: " name) {}))))})
