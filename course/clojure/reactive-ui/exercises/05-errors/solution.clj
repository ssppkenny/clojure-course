(defn errors [{:keys [name points]}]
  (cond-> []
    (clojure.string/blank? name) (conj "Name is required")
    (not (and (number? points) (<= 0 points 100))) (conj "Points must be 0 to 100")))
