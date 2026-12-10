(def animals
  (-> (make-hierarchy)
      (derive :pet/cat :pet/mammal)
      (derive :pet/dog :pet/mammal)
      (derive :pet/hamster :pet/mammal)
      (derive :pet/parrot :pet/bird)))

(defmulti covering :kind :hierarchy #'animals)

(defmethod covering :pet/mammal [_] :fur)
(defmethod covering :pet/bird [_] :feathers)
