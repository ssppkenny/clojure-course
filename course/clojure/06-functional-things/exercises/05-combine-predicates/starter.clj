(defn sunny? [day] (= (:sky day) :sun))
(defn rainy? [day] (= (:sky day) :rain))
(defn warm? [day] (>= (:temp day) 20))

(def not-rainy? nil) ; your code
(def nice-day? nil)  ; your code
