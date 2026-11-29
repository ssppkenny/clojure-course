(defmulti vehicle-description :kind)

(defmethod vehicle-description :bike [v]
  (str "A bike with " (:gears v) " gears"))

(defmethod vehicle-description :car [v]
  (str "A car with " (:doors v) " doors"))

(defmethod vehicle-description :electric-car [v]
  (str "A quiet electric car with " (:doors v) " doors"))

(defmethod vehicle-description :default [v]
  "Some vehicle")
