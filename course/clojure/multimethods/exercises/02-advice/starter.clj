(defmulti advice (fn [temp] nil))

(defmethod advice :freezing [_] "Wear a coat")
(defmethod advice :mild [_] "Take a jumper")
(defmethod advice :hot [_] "Drink water")
