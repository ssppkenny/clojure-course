(def creatures
  (-> (make-hierarchy)
      (derive :zoo/bat :zoo/mammal)
      (derive :zoo/bat :zoo/flyer)
      (derive :zoo/mole :zoo/mammal)
      (derive :zoo/sparrow :zoo/flyer)))

(defmulti moves :kind :hierarchy #'creatures)
(defmethod moves :zoo/mammal [_] :walks)
(defmethod moves :zoo/flyer [_] :flies)
(prefer-method moves :zoo/flyer :zoo/mammal)

(moves {:kind :zoo/bat})
