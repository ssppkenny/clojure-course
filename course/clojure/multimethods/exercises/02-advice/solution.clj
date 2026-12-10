(defmulti advice (fn [temp]
                   (cond
                     (< temp 0) :freezing
                     (< temp 20) :mild
                     :else :hot)))

(defmethod advice :freezing [_] "Wear a coat")
(defmethod advice :mild [_] "Take a jumper")
(defmethod advice :hot [_] "Drink water")
