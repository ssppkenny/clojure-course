(defmulti meet (fn [a b] [(:kind a) (:kind b)]))

(defmethod meet [:cat :dog] [_ _] "the cat hisses")
(defmethod meet [:dog :cat] [_ _] "the dog chases the cat")
(defmethod meet [:dog :dog] [_ _] "the dogs play")
(defmethod meet :default [_ _] "they ignore each other")
