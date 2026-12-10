(def animals
  (-> (make-hierarchy)
      (derive :pet/cat :pet/mammal)
      (derive :pet/dog :pet/mammal)
      (derive :pet/parrot :pet/bird)))

(defmulti covering :kind :hierarchy #'animals)

;; your code: two methods
